package com.github.tartaricacid.touhoulittlemaid.compat.immersivemelodies.server;

import net.minecraft.world.item.ItemStack;

public class ImmersiveMelodiesServerCompat {
    private static boolean IS_LOADED = false;

    public static void init() {
        IS_LOADED = true;
    }

    /**
     * 判定物品是否为 Immersive Melodies 的乐器。
     * <p>
     * 当前 Immersive Melodies 尚无 MC 26.3 构建（Modrinth 最新为 26.2），本兼容层恒为 false 占位。
     * 待 IM 推出 26.3 版后，应在本类（或平台私有内部类）中通过反射/字符串判定 {@code immersive_melodies}
     * 的乐器物品（旧实现为 {@code stack.getItem() instanceof immersive_melodies.item.InstrumentItem}），
     * 且不得直接 import IM API（软集成）。届时 {@code MobInteractMixin} 的注入逻辑即可自动生效。
     */
    public static boolean isInstrumentItem(ItemStack stack) {
        return false;
    }
}
