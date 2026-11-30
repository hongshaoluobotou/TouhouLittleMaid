package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

/**
 * 模组内置资源复制工具。
 *
 * <p>实际读取方式由加载器决定（jar 或开发环境目录），这里只做路径规范化。
 */
public final class GetJarResources {
    private GetJarResources() {
    }

    /**
     * 将模组内的目录复制到目标目录
     *
     * @param sourcePath 模组内相对路径
     * @param targetPath 目标目录
     */
    public static void copyFolder(String sourcePath, Path targetPath) throws IOException, URISyntaxException {
        // 必须是相对路径
        if (sourcePath.startsWith("/")) {
            sourcePath = sourcePath.substring(1);
        }
        Platform.get().copyModFolder(sourcePath, targetPath);
    }
}
