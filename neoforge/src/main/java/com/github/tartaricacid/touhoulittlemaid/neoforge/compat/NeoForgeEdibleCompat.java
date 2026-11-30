package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.compat.farmersdelight.FarmersDelightCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.jmc.JmcCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.kaleidoscope.KaleidoscopeCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry;

/**
 * NeoForge 端的可食用方块兼容注册。
 *
 * <p>公共初始化、冻结列表之前调用，把软依赖模组的可食用方块补进管理器中。
 */
public final class NeoForgeEdibleCompat {
    private NeoForgeEdibleCompat() {
    }

    public static void register(EdibleBlockRegistry registry) {
        KaleidoscopeCompat.addBlockFoods(registry);
        JmcCompat.addJmcEdible(registry);
        FarmersDelightCompat.addFarmersDelightEdible(registry);
    }
}
