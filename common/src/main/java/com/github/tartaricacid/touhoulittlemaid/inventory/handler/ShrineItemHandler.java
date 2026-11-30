package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import net.minecraft.world.item.ItemStack;

/**
 * 神龛的单个物品槽，只允许放入胶片
 */
public class ShrineItemHandler extends ItemStackContainer {
    public ShrineItemHandler() {
        super(1);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.is(InitItems.FILM.get());
    }
}
