package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.world.item.ItemStack;

/**
 * 加载器无关的物品能力判断。
 *
 * <p>26.3 的物品能力由 NeoForge 定义（{@code ItemAbility}），原版 26.3 尚未提供等价常量，
 * 因此公共代码不直接引用，而是按物品类型做等价判断。
 */
public final class ItemAbilitiesCompat {
    private ItemAbilitiesCompat() {
    }

    /**
     * 物品能否作为剪刀使用（剪羊毛、剪蜂巢等）
     *
     * @param stack 被检查的物品
     * @return 可用于剪刀相关操作时返回 {@code true}
     */
    public static boolean canShear(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.ShearsItem;
    }

    /**
     * 物品能否抛竿钓鱼
     *
     * @param stack 被检查的物品
     * @return 可抛竿时返回 {@code true}
     */
    public static boolean canCastFishingRod(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.FishingRodItem;
    }
}
