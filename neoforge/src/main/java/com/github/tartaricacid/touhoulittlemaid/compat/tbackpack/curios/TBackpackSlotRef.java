package com.github.tartaricacid.touhoulittlemaid.compat.tbackpack.curios;

import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.curios.CuriosSlotRef;
import com.github.tartaricacid.touhoulittlemaid.compat.tbackpack.TBackpackCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import java.util.function.Predicate;

/**
 * Travelers Backpack 的容器引用。
 *
 * <p>26.3 的 Travelers Backpack 通过 {@link Capabilities.Item#ITEM} 暴露背包物品的存储，
 * 这里直接取该能力而不是 {@code BackpackWrapper#getStorageForInputOutput()}：后者在 11.4.5 → 11.4.6
 * 之间把返回类型从 {@code inventory.handler.StorageAccessWrapper}（ItemHandler 风格）
 * 改成了 {@code inventory.StorageAccessWrapper}（{@link ResourceHandler} 风格），
 * 直接引用具体类型会让其中一个版本在运行期抛 {@code NoClassDefFoundError}。
 *
 * <p>写入会经能力落到物品的 {@code BACKPACK_CONTAINER} 数据组件，因此是持久化的。
 */
public class TBackpackSlotRef extends CuriosSlotRef {
    public TBackpackSlotRef(String slotType, int slotIndex) {
        super(slotType, slotIndex);
    }

    private ItemStack getBackpackStack(EntityMaid maid) {
        ItemStack stack = getCuriosStack(maid);
        if (TBackpackCompat.isBackpack(stack)) {
            return stack;
        }
        return ItemStack.EMPTY;
    }

    /**
     * 取背包物品的存储能力；模组未注册该能力（如更早的 Travelers Backpack）时返回 null，
     * 调用方按“空容器”处理，不抛异常。
     */
    @Nullable
    private static ResourceHandler<ItemResource> getStorage(ItemStack backpackStack) {
        ItemAccess access = ItemAccess.forStack(backpackStack);
        return backpackStack.getCapability(Capabilities.Item.ITEM, access);
    }

    @Override
    public boolean containing(EntityMaid maid, ItemStack itemToCheck) {
        ItemStack backpackStack = getBackpackStack(maid);
        if (backpackStack.isEmpty() || itemToCheck.isEmpty()) {
            return false;
        }
        ResourceHandler<ItemResource> handler = getStorage(backpackStack);
        if (handler == null) {
            return false;
        }
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getAmountAsLong(i) > 0 && handler.getResource(i).matches(itemToCheck)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack insert(EntityMaid maid, ItemStack itemStack, boolean simulate) {
        ItemStack backpackStack = getBackpackStack(maid);
        if (backpackStack.isEmpty()) {
            return itemStack;
        }
        ResourceHandler<ItemResource> handler = getStorage(backpackStack);
        if (handler == null) {
            return itemStack;
        }
        ItemResource resource = ItemResource.of(itemStack);
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, resource, itemStack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return resource.toStack(itemStack.getCount() - inserted);
        }
    }

    @Override
    public ItemStack extract(EntityMaid maid, Predicate<ItemStack> filter, int maxCount) {
        ItemStack backpackStack = getBackpackStack(maid);
        if (backpackStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ResourceHandler<ItemResource> handler = getStorage(backpackStack);
        if (handler == null) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < handler.size(); slot++) {
            long amount = handler.getAmountAsLong(slot);
            if (amount <= 0) {
                continue;
            }
            ItemResource resource = handler.getResource(slot);
            if (resource.isEmpty()) {
                continue;
            }
            int itemMaxStack = resource.getMaxStackSize();
            int effectiveMaxCount = (maxCount == -1)
                    ? itemMaxStack
                    : Math.min(maxCount, itemMaxStack);
            int extractCount = (int) Math.min(effectiveMaxCount, amount);
            if (extractCount <= 0 || !resource.test(filter)) {
                continue;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = handler.extract(slot, resource, extractCount, tx);
                if (extracted <= 0) {
                    continue;
                }
                tx.commit();
                return resource.toStack(extracted);
            }
        }
        return ItemStack.EMPTY;
    }
}
