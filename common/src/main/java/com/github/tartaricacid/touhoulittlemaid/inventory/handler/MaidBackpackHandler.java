package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidItemManager;
import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.item.BackpackLevel;
import net.minecraft.world.item.ItemStack;

/**
 * 女仆背包物品栏。容量由当前背包类型决定。
 */
public class MaidBackpackHandler extends ItemStackContainer {
    /**
     * 背包面板中作为装饰/渲染用途的槽位索引
     */
    public static final int BACKPACK_ITEM_SLOT = BackpackLevel.EMPTY_CAPACITY - 1;

    private final EntityMaid maid;

    public MaidBackpackHandler(int size, EntityMaid maid) {
        super(size, () -> maid.getMaidBackpackType().getAvailableMaxContainerIndex(), () -> { });
        this.maid = maid;
    }

    public EntityMaid getMaid() {
        return this.maid;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (maid.level().isClientSide()) {
            return;
        }
        // 菜单和读档都会触发 setChanged。保留独立快照，避免原地修改物品栈时漏同步。
        ItemStack decoration = getItem(BACKPACK_ITEM_SLOT);
        if (!ItemStack.matches(decoration, maid.getBackpackShowItem())) {
            maid.setBackpackShowItem(decoration.copy());
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        // 客户端会在发送拖拽操作前筛选槽位。黑名单没有同步，只在服务端检查。
        if (maid.level().isClientSide()) {
            return stack.getItem().canFitInsideContainerItems();
        }
        return MaidItemManager.canInsertItem(stack);
    }
}
