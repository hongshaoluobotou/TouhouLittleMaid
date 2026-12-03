package com.github.tartaricacid.touhoulittlemaid.platform.item;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * A container view whose slots can be transferred through the platform storage API.
 *
 * <p>Unlike mutating the {@link ItemStack} returned by {@link Container#getItem(int)},
 * these methods report the amount actually accepted or extracted by the backing storage.
 */
public interface ItemTransferContainer extends Container {
    /**
     * Inserts as much as possible into the specified slot.
     *
     * @return the remainder, or {@link ItemStack#EMPTY} if the whole stack was accepted
     */
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    /**
     * Extracts up to {@code amount} items from the specified slot.
     *
     * @return the extracted stack, or {@link ItemStack#EMPTY} if nothing was extracted
     */
    ItemStack extractItem(int slot, int amount, boolean simulate);
}
