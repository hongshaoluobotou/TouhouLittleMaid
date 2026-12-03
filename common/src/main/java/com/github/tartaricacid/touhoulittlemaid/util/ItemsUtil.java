package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidRequestItemEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.AvailableMaidInvContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.BaubleItemHandler;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.item.ItemTransferContainer;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * 物品栏相关的通用工具。
 *
 * <p>统一使用 vanilla {@link Container} 视图，不再依赖加载器特有的 Transfer API。
 */
public final class ItemsUtil {
    private ItemsUtil() {
    }

    /**
     * 直接设置对应槽位的物品堆
     */
    public static void setStackInSlot(Container container, int slot, ItemStack stack) {
        container.setItem(slot, stack);
    }

    /**
     * 向容器插入物品，优先堆叠到已有堆中
     *
     * @return 未能插入的剩余物品
     */
    public static ItemStack insertItemStacked(Container container, ItemStack stack, boolean simulate, @Nullable Object parent) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remaining = stack.copy();
        int size = container.getContainerSize();
        for (int i = 0; i < size && !remaining.isEmpty(); i++) {
            ItemStack existing = container.getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                remaining = insertItem(container, i, remaining, simulate);
            }
        }
        for (int i = 0; i < size && !remaining.isEmpty(); i++) {
            if (container.getItem(i).isEmpty()) {
                remaining = insertItem(container, i, remaining, simulate);
            }
        }
        return remaining.isEmpty() ? ItemStack.EMPTY : remaining;
    }

    /** 插入指定槽位，返回实际未被接受的物品，不修改调用方的物品堆。 */
    public static ItemStack insertItem(Container container, int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (slot < 0 || slot >= container.getContainerSize()) {
            return stack.copy();
        }
        if (container instanceof ItemTransferContainer transfer) {
            return transfer.insertItem(slot, stack, simulate);
        }
        if (!container.canPlaceItem(slot, stack)) {
            return stack.copy();
        }
        ItemStack existing = container.getItem(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
            return stack.copy();
        }
        int limit = Math.min(container.getMaxStackSize(stack), stack.getMaxStackSize());
        int move = Math.min(stack.getCount(), Math.max(0, limit - existing.getCount()));
        if (move > 0 && !simulate) {
            container.setItem(slot, stack.copyWithCount(existing.getCount() + move));
            container.setChanged();
        }
        return move == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - move);
    }

    /**
     * 从容器中提取物品
     */
    public static ItemStack extractItem(Container container, int index, int amount, boolean simulate, @Nullable Object parent) {
        if (index < 0 || index >= container.getContainerSize() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (container instanceof ItemTransferContainer transfer) {
            return transfer.extractItem(index, amount, simulate);
        }
        ItemStack stack = container.getItem(index);
        if (stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        int extracted = Math.min(amount, stack.getCount());
        ItemStack result = stack.copyWithCount(extracted);
        if (!simulate) {
            result = container.removeItem(index, extracted);
            container.setChanged();
        }
        return result;
    }

    /**
     * 掉落指定起始、结束槽位的物品
     */
    public static void dropEntityItems(Entity entity, Container container, int startIndex, int endIndex, @Nullable Object parent) {
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stackInSlot = container.getItem(i);
            ItemStack extractItem = extractItem(container, i, stackInSlot.getCount(), false, parent);
            if (!extractItem.isEmpty() && entity.level() instanceof ServerLevel serverLevel) {
                entity.spawnAtLocation(serverLevel, extractItem);
            }
        }
    }

    public static void dropEntityItems(Entity entity, Container container, int startIndex, @Nullable Object parent) {
        dropEntityItems(entity, container, startIndex, container.getContainerSize(), parent);
    }

    public static void dropEntityItems(Entity entity, Container container, @Nullable Object parent) {
        dropEntityItems(entity, container, 0, container.getContainerSize(), parent);
    }

    /**
     * 传入容器和判定条件 filter，获取对应的格子数
     *
     * @return 如果没找到，返回 -1
     */
    public static int findStackSlot(Container handler, Predicate<ItemStack> filter) {
        return findStackSlot(handler, filter, -1);
    }

    /**
     * 在女仆物品栏中找不到时会触发 {@link MaidRequestItemEvent}，尝试从外部存储请求物品。
     *
     * @return 如果没找到，返回 -1
     */
    public static int findStackSlot(Container handler, Predicate<ItemStack> filter, int maxCount) {
        for (int i = 0; i < handler.getContainerSize(); i++) {
            if (filter.test(handler.getItem(i))) {
                return i;
            }
        }

        if (!(handler instanceof AvailableMaidInvContainer maidInv) || maidInv.getMaid().level().isClientSide()) {
            return -1;
        }

        MaidRequestItemEvent event = new MaidRequestItemEvent(maidInv.getMaid(), filter, maxCount);
        Platform.get().postEvent(event);
        ItemStack requested = event.getRequestedItem();
        if (requested.isEmpty()) {
            return -1;
        }

        for (int i = 0; i < handler.getContainerSize(); i++) {
            if (filter.test(handler.getItem(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 获取符合条件的 slot 列表
     */
    public static List<Integer> getFilterStackSlots(Container handler, Predicate<ItemStack> filter) {
        IntList slots = new IntArrayList();
        for (int i = 0; i < handler.getContainerSize(); i++) {
            if (filter.test(handler.getItem(i))) {
                slots.add(i);
            }
        }
        return slots;
    }

    public static boolean isStackIn(Container handler, Predicate<ItemStack> filter) {
        return findStackSlot(handler, filter) >= 0;
    }

    public static boolean isStackIn(EntityMaid maid, Predicate<ItemStack> filter) {
        return findStackSlot(maid.getAvailableInv(false), filter) >= 0;
    }

    /**
     * 获取符合 filter 的第一个物品
     */
    public static ItemStack getStack(Container handler, Predicate<ItemStack> filter) {
        int slotIndex = findStackSlot(handler, filter);
        return slotIndex >= 0 ? handler.getItem(slotIndex) : ItemStack.EMPTY;
    }

    public static ItemStack getStack(EntityMaid maid, Predicate<ItemStack> filter) {
        return getStack(maid.getAvailableInv(false), filter);
    }

    /**
     * 获取女仆饰品栏的饰品数据
     */
    public static int getBaubleSlotInMaid(EntityMaid maid, IMaidBauble bauble) {
        BaubleItemHandler handler = maid.getMaidBauble();
        return handler.getBaubleSlot(bauble);
    }

    public static boolean hasBaubleItemInMaid(EntityMaid maid, Item bauble) {
        BaubleItemHandler handler = maid.getMaidBauble();
        return handler.containsItem(bauble);
    }

    public static boolean hasBaubleStackInMaid(EntityMaid maid, ItemStack bauble) {
        return hasBaubleItemInMaid(maid, bauble.getItem());
    }

    /**
     * 获取物品 ID
     */
    public static String getItemId(Item item) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        Preconditions.checkNotNull(key);
        return key.toString();
    }

    /**
     * 获取物品
     */
    public static ItemStack getItemStack(String itemId) {
        Identifier resourceLocation = Identifier.parse(itemId);
        Item value = BuiltInRegistries.ITEM.getValue(resourceLocation);
        return new ItemStack(value);
    }

    public static void giveItemToMaid(EntityMaid maid, ItemStack itemStack) {
            Container inv = maid.getAvailableInv(false);
        ItemStack stack = insertItemStacked(inv, itemStack, false, null);
        if (!stack.isEmpty()) {
            ItemEntity itemEntity = new ItemEntity(maid.level(), maid.getX(), maid.getY() + 0.5, maid.getZ(), stack);
            maid.level().addFreshEntity(itemEntity);
        }
    }

    /**
     * 判断玩家主背包（包括快捷栏）能否插入物品
     */
    public static boolean canItemInsert(Player player, ItemStack testStack) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack slot = inventory.getItem(i);
            if (slot.isEmpty()) {
                return true;
            }
            if (ItemStack.isSameItemSameComponents(slot, testStack)
                && slot.getCount() + testStack.getCount() <= slot.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    public static NonNullList<ItemStack> containerToItemList(Container container) {
        NonNullList<ItemStack> itemStack = NonNullList.create();
        for (int i = 0; i < container.getContainerSize(); i++) {
            itemStack.add(container.getItem(i));
        }
        return itemStack;
    }

    public static void fillContainerByItemList(Container container, List<ItemStack> itemStack) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            container.setItem(i, i < itemStack.size() ? itemStack.get(i) : ItemStack.EMPTY);
        }
    }

    public static void saveContainer(Container container, String key, ValueOutput valueOutput) {
        valueOutput.store(key, ItemStack.OPTIONAL_CODEC.listOf(), containerToItemList(container));
    }

    /**
     * 从物品的 {@code minecraft:container} 组件读取内容到容器
     */
    public static void loadContainerFromComponent(Container container, ItemStack stack) {
        var component = stack.get(net.minecraft.core.component.DataComponents.CONTAINER);
        if (component == null) {
            return;
        }
        NonNullList<ItemStack> contents = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        component.copyInto(contents);
        for (int i = 0; i < contents.size(); i++) {
            container.setItem(i, contents.get(i));
        }
    }

    /**
     * 将容器内容写入物品的 {@code minecraft:container} 组件
     */
    public static void saveContainerToComponent(Container container, ItemStack stack) {
        NonNullList<ItemStack> stacks = NonNullList.create();
        for (int i = 0; i < container.getContainerSize(); i++) {
            stacks.add(container.getItem(i));
        }
        stack.set(net.minecraft.core.component.DataComponents.CONTAINER,
                net.minecraft.world.item.component.ItemContainerContents.fromItems(stacks));
    }

    public static void loadContainer(Container container, String key, ValueInput valueInput) {
        valueInput.read(key, ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(l -> fillContainerByItemList(container, l));
    }
}
