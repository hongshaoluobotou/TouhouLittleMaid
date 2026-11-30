package com.github.tartaricacid.touhoulittlemaid.compat.tbackpack;

import com.tiviacz.travelersbackpack.item.TravelersBackpackItem;
import net.minecraft.world.item.ItemStack;

/**
 * 隔离 Travelers Backpack 类型的判定类：只有 {@link TBackpackCompat} 已确认 mod 加载后才会被触达。
 *
 * <p>26.3 的物品包名由 1.21 的 {@code com.tiviacz.travelersbackpack.items} 改为
 * {@code com.tiviacz.travelersbackpack.item}。
 */
public class TBackpackCompatInner {
    public static boolean isBackpack(ItemStack stack) {
        return stack.getItem() instanceof TravelersBackpackItem;
    }
}
