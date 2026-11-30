package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidItemManager;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.world.item.ItemStack;

/**
 * 无线 IO 过滤列表物品栏，每个槽位只放一个物品
 */
public class WirelessIOItemHandler extends ItemStackContainer {
    public static final int FILTER_LIST_SIZE = 9;

    public WirelessIOItemHandler() {
        super(FILTER_LIST_SIZE);
    }

    /**
     * 绑定到手持的无线 IO 物品，变更自动写回物品的 {@code minecraft:container} 组件。
     */
    public WirelessIOItemHandler(ItemStack stack) {
        super(FILTER_LIST_SIZE);
        this.stack = stack;
        ItemsUtil.loadContainerFromComponent(this, stack);
        this.saveOnChange = true;
    }

    private ItemStack stack;
    private boolean saveOnChange = false;

    @Override
    public void setChanged() {
        super.setChanged();
        if (saveOnChange && this.stack != null) {
            ItemsUtil.saveContainerToComponent(this, this.stack);
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return MaidItemManager.canInsertItem(stack);
    }
}
