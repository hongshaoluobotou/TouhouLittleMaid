package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * NeoForge 端的模组资源与注解扫描工具。
 */
public final class NeoForgeModResources {
    private NeoForgeModResources() {
    }

    /**
     * 将模组 jar（或开发环境目录）中的目录复制到目标目录
     *
     * <p>不能直接用 {@code IModFile#getFilePath()} 拼路径：生产环境它是 jar 文件路径，
     * 开发环境它是 {@code build/classes/java/main}（资源实际在 {@code build/resources/main}），
     * 两种情况下 {@code resolve(prefix)} 都不是目录。改用 {@link IModFile#getContents()} 的
     * {@code visitContent}，由 FML 统一处理「目录 / jar / 多内容根（classes + resources）」三种情形。
     */
    public static void copyFolder(String sourcePath, Path targetPath) throws IOException {
        String normalized = sourcePath.startsWith("/") ? sourcePath.substring(1) : sourcePath;
        String prefix = normalized.endsWith("/") ? normalized : normalized + "/";

        IModFile modFile;
        try {
            modFile = ModList.get().getModFileById(ModInfo.MOD_ID).getFile();
        } catch (Exception e) {
            throw new IOException("无法定位模组文件", e);
        }

        int[] copied = {0};
        try {
            modFile.getContents().visitContent(prefix, (name, resource) -> {
                if (!name.startsWith(prefix)) {
                    return;
                }
                try {
                    Path target = targetPath.resolve(name.substring(prefix.length()));
                    Path parentDir = target.getParent();
                    if (parentDir != null) {
                        Files.createDirectories(parentDir);
                    }
                    try (InputStream in = resource.open()) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                    copied[0]++;
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }

        if (copied[0] == 0) {
            throw new IOException("未找到资源路径: " + prefix);
        }
    }

    /**
     * 扫描所有模组中包含指定注解的类
     */
    public static Set<String> getAnnotatedClassNames(Class<?> annotationClass) {
        Type annotationType = Type.getType(annotationClass);
        Set<String> result = new LinkedHashSet<>();
        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData data : scanData.getAnnotations()) {
                if (Objects.equals(data.annotationType(), annotationType)) {
                    result.add(data.memberName());
                }
            }
        }
        return result;
    }

    /**
     * @return 模组资源根路径（仅开发环境可用）
     */
    public static Optional<Path> getSourcePath(String path) {
        try {
            URI uri = ModList.get().getModFileById(ModInfo.MOD_ID).getFile().getFilePath().toUri();
            if (!"file".equals(uri.getScheme())) {
                return Optional.empty();
            }
            return Optional.of(Path.of(uri).resolve(path));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
