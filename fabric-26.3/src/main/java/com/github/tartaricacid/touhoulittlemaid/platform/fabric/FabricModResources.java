package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Fabric 端的模组资源与注解扫描工具。
 *
 * <p>Fabric 没有等价的注解扫描数据，这里改为遍历模组根路径下的 class 文件并用 ASM 读取类注解。
 */
public final class FabricModResources {
    private FabricModResources() {
    }

    /**
     * 将模组 jar（或开发环境目录）中的目录复制到目标目录
     */
    public static void copyFolder(String sourcePath, Path targetPath) throws IOException {
        String normalized = sourcePath.startsWith("/") ? sourcePath.substring(1) : sourcePath;
        String prefix = normalized.endsWith("/") ? normalized : normalized + "/";

        ModContainer container = FabricLoader.getInstance().getModContainer(ModInfo.MOD_ID)
                .orElseThrow(() -> new IOException("未找到模组: " + ModInfo.MOD_ID));

        // 开发环境：根路径是目录
        for (Path root : container.getRootPaths()) {
            Path source = root.resolve(prefix);
            if (Files.isDirectory(source)) {
                copyDirectory(source, targetPath);
                return;
            }
        }

        // 打包环境：根路径形如 /path/to.jar!/
        for (Path root : container.getRootPaths()) {
            String rootString = root.toString();
            int separator = rootString.indexOf("!/");
            if (separator > 0) {
                Path jarPath = Path.of(rootString.substring(0, separator));
                copyFromZip(jarPath, prefix, targetPath);
                return;
            }
        }
        throw new IOException("未找到资源路径: " + prefix);
    }

    private static void copyDirectory(Path root, Path targetPath) throws IOException {
        try (Stream<Path> stream = Files.walk(root)) {
            for (Path source : stream.filter(Files::isRegularFile).toList()) {
                Path relative = root.relativize(source);
                Path target = targetPath.resolve(relative.toString());
                Path parentDir = target.getParent();
                if (parentDir != null && !Files.isDirectory(parentDir)) {
                    Files.createDirectories(parentDir);
                }
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static void copyFromZip(Path jarPath, String prefix, Path targetPath) throws IOException {
        try (ZipFile zipFile = new ZipFile(jarPath.toFile())) {
            var entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().startsWith(prefix)) {
                    continue;
                }
                Path target = targetPath.resolve(entry.getName().substring(prefix.length()));
                Path parentDir = target.getParent();
                if (parentDir != null && !Files.isDirectory(parentDir)) {
                    Files.createDirectories(parentDir);
                }
                try (InputStream in = zipFile.getInputStream(entry)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    /**
     * 扫描所有模组中标注了指定注解的类
     */
    public static Set<String> getAnnotatedClassNames(Class<?> annotationClass) {
        String annotationDescriptor = Type.getType(annotationClass).getDescriptor();
        Set<String> result = new LinkedHashSet<>();
        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            for (Path root : container.getRootPaths()) {
                scanRoot(root, annotationDescriptor, result);
            }
        }
        return result;
    }

    private static void scanRoot(Path root, String annotationDescriptor, Set<String> result) {
        if (Files.isDirectory(root)) {
            try (Stream<Path> stream = Files.walk(root)) {
                for (Path file : stream.filter(Files::isRegularFile).toList()) {
                    if (!file.toString().endsWith(".class")) {
                        continue;
                    }
                    String className = toClassName(root.relativize(file).toString());
                    try (InputStream in = Files.newInputStream(file)) {
                        addIfAnnotated(in.readAllBytes(), className, annotationDescriptor, result);
                    }
                }
            } catch (IOException ignored) {
                // 忽略无法读取的模组目录
            }
            return;
        }

        String rootString = root.toString();
        int separator = rootString.indexOf("!/");
        if (separator > 0) {
            Path jarPath = Path.of(rootString.substring(0, separator));
            String innerPrefix = rootString.substring(separator + 2);
            try (ZipFile zipFile = new ZipFile(jarPath.toFile())) {
                var entries = zipFile.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                        continue;
                    }
                    if (!innerPrefix.isEmpty() && !entry.getName().startsWith(innerPrefix)) {
                        continue;
                    }
                    String relative = innerPrefix.isEmpty() ? entry.getName() : entry.getName().substring(innerPrefix.length());
                    try (InputStream in = zipFile.getInputStream(entry)) {
                        addIfAnnotated(in.readAllBytes(), toClassName(relative), annotationDescriptor, result);
                    }
                }
            } catch (IOException ignored) {
                // 忽略无法读取的模组
            }
        }
    }

    private static String toClassName(String relativePath) {
        String name = relativePath.replace('/', '.').replace('\\', '.');
        return name.endsWith(".class") ? name.substring(0, name.length() - 6) : name;
    }

    private static void addIfAnnotated(byte[] classBytes, String className, String annotationDescriptor, Set<String> result) {
        AtomicBoolean found = new AtomicBoolean(false);
        ClassReader reader = new ClassReader(classBytes);
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public org.objectweb.asm.AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                if (descriptor.equals(annotationDescriptor)) {
                    found.set(true);
                }
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        if (found.get()) {
            result.add(className);
        }
    }

    /**
     * @return 模组资源根路径（仅开发环境可用）
     */
    public static Optional<Path> getSourcePath(String path) {
        ModContainer container = FabricLoader.getInstance().getModContainer(ModInfo.MOD_ID).orElse(null);
        if (container == null) {
            return Optional.empty();
        }
        return container.getRootPaths().stream()
                .filter(Files::isDirectory)
                .map(root -> root.resolve(path))
                .findFirst();
    }
}
