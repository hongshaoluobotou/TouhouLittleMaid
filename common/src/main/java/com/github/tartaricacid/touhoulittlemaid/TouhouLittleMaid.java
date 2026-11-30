package com.github.tartaricacid.touhoulittlemaid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 加载器无关的模组常量与扩展列表。
 *
 * <p>基于 NeoForge 的 {@code @Mod} 入口点位于 {@code neoforge} 模块。
 */
public final class TouhouLittleMaid {
    public static final String MOD_ID = "touhou_little_maid";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static java.util.List<com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid> EXTENSIONS =
            com.google.common.collect.Lists.newArrayList();
    public static boolean DEBUG =
            !com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().isDevelopmentEnvironment();

    private TouhouLittleMaid() {
    }
}
