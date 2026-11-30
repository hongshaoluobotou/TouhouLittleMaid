package com.github.tartaricacid.touhoulittlemaid.platform;


/**
 * 运行环境判断。使用 Fabric Loader 的 {@link EnvType}，NeoForge 端同样可以读取该类。
 */
public final class EnvHelper {
    private EnvHelper() {
    }

    /**
     * @return 是否运行在客户端
     */
    public static boolean isClient() {
        return !isDedicatedServer();
    }

    /**
     * @return 是否运行在专用服务端
     */
    public static boolean isDedicatedServer() {
        return Platform.get().getEnvironmentType() == EnvType.SERVER;
    }

    /**
     * @return 当前运行环境
     */
    public static EnvType getEnvType() {
        return Platform.get().getEnvironmentType();
    }
}
