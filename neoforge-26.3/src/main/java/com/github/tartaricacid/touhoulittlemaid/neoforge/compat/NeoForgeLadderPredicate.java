package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.util.LadderUtil;

/**
 * NeoForge 端的梯子判定注册。
 */
public final class NeoForgeLadderPredicate {
    private NeoForgeLadderPredicate() {
    }

    /**
     * 注册基于 NeoForge {@code IBlockStateExtension#isLadder} 的判定
     */
    public static void register() {
        LadderUtil.setPredicate((state, level, pos, entity) -> state.isLadder(level, pos, entity));
    }
}
