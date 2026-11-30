package com.github.tartaricacid.touhoulittlemaid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 加载器无关的模组基础常量。
 *
 * <p>加载器特有的入口点与扩展列表仍位于各加载器模块中。
 */
public final class ModInfo {
    public static final String MOD_ID = "touhou_little_maid";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    private ModInfo() {
    }
}
