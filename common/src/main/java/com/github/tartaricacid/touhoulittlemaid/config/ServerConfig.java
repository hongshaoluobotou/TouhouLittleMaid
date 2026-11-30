package com.github.tartaricacid.touhoulittlemaid.config;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * 服务端同步配置。
 */
public final class ServerConfig {
    private static final String TRANSLATE_KEY = "config.touhou_little_maid.render";
    private static boolean initialized = false;

    // 客户端需要下载的包
    public static IConfigValue<List<? extends String>> CLIENT_PACK_DOWNLOAD_URLS;

    // 开启女仆 AI 耗时检测
    public static IConfigValue<Boolean> MAID_AI_TIME_DEBUG;

    // 女仆备份机制
    public static IConfigValue<Integer> MAID_BACKUP_INTERVAL_SECONDS;
    public static IConfigValue<Integer> MAID_BACKUP_MAX_COUNT;

    private ServerConfig() {
    }

    /**
     * 初始化服务端配置（由平台自行创建构建器，目前仅 Fabric 使用）
     */
    public static void init() {
        if (initialized) {
            return;
        }
        init(Platform.get().createConfigBuilder(null));
    }

    /**
     * 初始化服务端配置
     *
     * @param builder 平台提供的配置构建器
     */
    public static void init(IConfigBuilder builder) {
        if (initialized) {
            return;
        }
        initialized = true;

        builder.comment("The maid pack that the client player needs to download, needs to fill in the URL value of the file");
        builder.comment("Example: [\"https://www.dropbox.com/download/apple.zip\", \"https://www.dropbox.com/download/cat.zip\"]");
        CLIENT_PACK_DOWNLOAD_URLS = builder.defineList("ClientPackDownloadUrls", Lists.newArrayList());

        builder.comment("When turned on, when the maid AI executes more than 50ms, the entity information of the problem will be logged");
        MAID_AI_TIME_DEBUG = builder.define("MaidAITimeDebug", false);

        builder.comment("The interval time (in seconds) for the maid backup mechanism to back up maid data");
        MAID_BACKUP_INTERVAL_SECONDS = builder.defineInRange("MaidBackupIntervalSeconds", 60 * 3, 5, Integer.MAX_VALUE);

        builder.comment("The maximum number of backups for each player when the maid backup mechanism is enabled");
        MAID_BACKUP_MAX_COUNT = builder.defineInRange("MaidBackupMaxCount", 3, 1, 64);
    }

    private static String translateKey(String key) {
        return TRANSLATE_KEY + "." + key;
    }
}
