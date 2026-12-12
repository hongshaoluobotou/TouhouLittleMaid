package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.config.ServerConfig;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.*;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge 端的配置定义。
 */
public final class NeoForgeConfigs {
    private NeoForgeConfigs() {
    }

    /**
     * 通用（客户端）配置
     */
    public static ModConfigSpec local() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MaidConfig.init(new NeoForgeConfigBuilder(builder));
        ChairConfig.init(new NeoForgeConfigBuilder(builder));
        MiscConfig.init(new NeoForgeConfigBuilder(builder));
        RenderConfig.init(new NeoForgeConfigBuilder(builder));
        AIConfig.init(new NeoForgeConfigBuilder(builder));
        return builder.build();
    }

    /**
     * 服务端同步配置
     */
    public static ModConfigSpec synced() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        // 必须走 ServerConfig 的定义，否则静态字段不会持有 ConfigValue，运行时读取会 NPE
        ServerConfig.init(new NeoForgeConfigBuilder(builder));
        return builder.build();
    }
}
