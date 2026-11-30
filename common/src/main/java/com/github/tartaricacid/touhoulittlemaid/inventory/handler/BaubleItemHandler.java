package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Set;
import java.util.function.BiPredicate;

/**
 * 女仆饰品栏。每个槽位同时维护对应的 {@link IMaidBauble} 实例。
 */
public class BaubleItemHandler extends ItemStackContainer {
    /**
     * 存储 IMaidBauble 对象的数组，该数组和饰品栏不同等大小
     */
    private final Int2ObjectSortedMap<IMaidBauble> baubles = new Int2ObjectRBTreeMap<>();
    /**
     * 存储所有物品的缓存集合，用于提高查询效率
     */
    private final Set<Item> baubleItemsCache = Sets.newHashSet();

    public BaubleItemHandler() {
        this(1);
    }

    public BaubleItemHandler(int size) {
        super(size);
    }

    private void setBaubleInSlot(int slot, IMaidBauble bauble) {
        this.validateSlotIndex(slot);
        if (bauble == null) {
            this.baubles.remove(slot);
        } else {
            this.baubles.put(slot, bauble);
        }
    }

    public IMaidBauble getBaubleInSlot(int slot) {
        if (this.getItem(slot).isEmpty()) {
            return null;
        }
        return this.baubles.get(slot);
    }

    @Override
    public void setChanged() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.updateBaubles(i);
        }
        this.updateBaublesCache();
    }

    protected void updateBaubles(int slot) {
        ItemStack stack = this.getItem(slot);
        if (stack.isEmpty()) {
            this.setBaubleInSlot(slot, null);
        } else {
            this.setBaubleInSlot(slot, BaubleManager.getBauble(stack));
        }
    }

    protected void updateBaublesCache() {
        this.baubleItemsCache.clear();
        for (int baubleSlot : this.baubles.keySet()) {
            ItemStack stack = this.getItem(baubleSlot);
            if (!stack.isEmpty()) {
                this.baubleItemsCache.add(stack.getItem());
            }
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return BaubleManager.getBauble(stack) != null;
    }

    /**
     * 从值存储中读取
     */
    public void deserialize(ValueInput input) {
        com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil.loadContainer(this, "Items", input);
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.updateBaubles(i);
        }
        this.updateBaublesCache();
    }

    /**
     * 写入值存储
     */
    public void serialize(ValueOutput output) {
        com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil.saveContainer(this, "Items", output);
    }

    public boolean fireEvent(BiPredicate<IMaidBauble, ItemStack> function) {
        var iterator = this.baubles.int2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            int slot = entry.getIntKey();
            IMaidBauble bauble = entry.getValue();
            ItemStack stack = this.getItem(slot);
            if (stack.isEmpty()) {
                iterator.remove();
                continue;
            }
            if (function.test(bauble, stack)) {
                return true;
            }
        }
        return false;
    }

    public int getBaubleSlot(IMaidBauble bauble) {
        for (var entry : this.baubles.int2ObjectEntrySet()) {
            if (entry.getValue() == bauble) {
                return entry.getIntKey();
            }
        }
        return -1;
    }

    public boolean containsItem(Item item) {
        return this.baubleItemsCache.contains(item);
    }

    public void clearAll() {
        this.clearContent();
        this.baubles.clear();
        this.baubleItemsCache.clear();
    }

    /**
     * 获取需要同步到客户端饰品
     */
    public Int2ObjectSortedMap<ItemStack> getSyncClientBauble(EntityMaid maid) {
        Int2ObjectSortedMap<ItemStack> sync = new Int2ObjectRBTreeMap<>();
        for (var entry : this.baubles.int2ObjectEntrySet()) {
            int index = entry.getIntKey();
            ItemStack stack = this.getItem(index);
            if (entry.getValue().syncClient(maid, stack)) {
                sync.put(index, stack);
            }
        }
        return sync;
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= this.getContainerSize()) {
            throw new RuntimeException("Slot " + slot + " not in valid range - [0," + this.getContainerSize() + ")");
        }
    }
}
