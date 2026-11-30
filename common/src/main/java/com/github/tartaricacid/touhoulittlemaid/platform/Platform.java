package com.github.tartaricacid.touhoulittlemaid.platform;

import java.util.ServiceLoader;

/**
 * 平台抽象入口。各加载器模块通过 {@code META-INF/services} 注册自己的 {@link IPlatformHelper} 实现。
 */
public final class Platform {
    private static final IPlatformHelper HELPER;

    static {
        HELPER = ServiceLoader.load(IPlatformHelper.class, Platform.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No IPlatformHelper implementation found"));
    }

    private Platform() {
    }

    public static IPlatformHelper get() {
        return HELPER;
    }
}
