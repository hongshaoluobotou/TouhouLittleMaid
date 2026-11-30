package com.github.tartaricacid.touhoulittlemaid.config;

import com.github.tartaricacid.touhoulittlemaid.config.subconfig.*;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;

/**
 * 通用（客户端）配置。
 */
public final class CommonConfig {
    private static boolean initialized = false;

    private CommonConfig() {
    }

    /**
     * 初始化通用配置
     */
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        IConfigBuilder builder = Platform.get().createConfigBuilder(null);
        MaidConfig.init(builder);
        ChairConfig.init(builder);
        MiscConfig.init(builder);
        RenderConfig.init(builder);
        AIConfig.init(builder);
    }
}
