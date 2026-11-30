package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import net.minecraft.world.item.ItemStack;

/**
 * 祭坛的单个物品槽
 */
public class AltarItemHandler extends ItemStackContainer {
    public AltarItemHandler() {
        super(1);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getCount() <= 1;
    }
}
