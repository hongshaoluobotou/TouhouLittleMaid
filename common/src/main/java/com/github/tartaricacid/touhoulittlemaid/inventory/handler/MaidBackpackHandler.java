package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.item.ItemStack;

/**
 * 女仆背包物品栏。容量由当前背包类型决定。
 */
public class MaidBackpackHandler extends ItemStackContainer {
    /**
     * 背包面板中作为装饰/渲染用途的槽位索引
     */
    public static final int BACKPACK_ITEM_SLOT = 0;

    private final EntityMaid maid;

    public MaidBackpackHandler(int size, EntityMaid maid) {
        super(size, () -> maid.getMaidBackpackType().getAvailableMaxContainerIndex(), () -> { });
        this.maid = maid;
    }

    public EntityMaid getMaid() {
        return this.maid;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidItemManager.canInsertItem(stack);
    }
}
