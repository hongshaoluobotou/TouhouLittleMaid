package com.github.tartaricacid.touhoulittlemaid.inventory;

import net.minecraft.world.item.ItemStack;

/**
 * 只读的物品槽视图
 */
@FunctionalInterface
public interface SlotAccess {
    /**
     * @return 当前槽位物品堆
     */
    ItemStack get();
}
