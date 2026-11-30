package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.world.item.ItemStack;

/**
 * 加载器无关的物品能力判断。
 *
 * <p>NeoForge 查询物品能力，Fabric 按原版物品类型判断。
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
        return Platform.get().getItemCapabilityHelper().canShear(stack);
    }

    /**
     * 物品能否抛竿钓鱼
     *
     * @param stack 被检查的物品
     * @return 可抛竿时返回 {@code true}
     */
    public static boolean canCastFishingRod(ItemStack stack) {
        return Platform.get().getItemCapabilityHelper().canCastFishingRod(stack);
    }
}
