package com.github.tartaricacid.touhoulittlemaid.client.resource.loader;

import com.github.tartaricacid.touhoulittlemaid.client.resource.accessor.FileResourceAccessor;
import com.github.tartaricacid.touhoulittlemaid.client.resource.accessor.ZipResourceAccessor;
import com.github.tartaricacid.touhoulittlemaid.client.sound.CustomSoundLoader;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.LOGGER;

final class CustomPackReader {
    private static final Marker MARKER = MarkerManager.getMarker("CustomPackReader");
    // 旧正则 ^assets/([\w.]+)/$ 只能匹配「目录条目」，很多打包工具只写文件条目、不写目录条目，
    // 导致 MaidPackLoader/ChairPackLoader/CustomSoundLoader 一次都不被调用，包静默不加载。
    // 改成匹配「assets/<domain>/...」即可同时覆盖目录条目与文件条目。
    private static final Pattern DOMAIN = Pattern.compile("^assets/([a-z0-9_.-]+)/");

    static void readFolder(File root) {
        try {
            File[] domainFiles = root.toPath()
                    .resolve("assets")
                    .toFile()
                    .listFiles((dir, name) -> true);
            if (domainFiles == null) {
                return;
            }
            Path rootPath = root.toPath();
            var accessor = new FileResourceAccessor(rootPath);
            for (File domainDir : domainFiles) {
                if (domainDir.isDirectory()) {
                    String domain = domainDir.getName();
                    MaidPackLoader.loadPack(accessor, domain);
                    ChairPackLoader.loadPack(accessor, domain);
                    LanguageLoader.readLanguageFile(rootPath, domain);
                    CustomSoundLoader.loadSoundPack(rootPath, domain);
                }
            }
        } catch (IOException ioException) {
            LOGGER.error(MARKER, "Failed to read custom pack folder {}", root, ioException);
        }
    }

    static void readZip(File file) {
        try (ZipFile zipFile = new ZipFile(file)) {
            Enumeration<? extends ZipEntry> iteration = zipFile.entries();
            Path path = Paths.get(zipFile.getName());
            var accessor = new ZipResourceAccessor(path);
            // 先收集所有 domain 与语言文件条目，再「每个 domain 只加载一次」，避免同一 zip 内多个条目触发重复全量加载。
            // 旧实现每遍历一个非 domain 条目就调一次 LanguageLoader.readLanguageFile → 内部 zipFile.getEntry 按名查找，
            // 千级条目下是 O(n²) 的重复扫描；现在改为单次遍历分类收集语言条目，最后统一加载（语义不变）。
            Set<String> domains = new LinkedHashSet<>();
            List<String> languageFiles = new ArrayList<>();
            while (iteration.hasMoreElements()) {
                String filePath = iteration.nextElement().getName();
                Matcher matcher = DOMAIN.matcher(filePath);
                if (matcher.find()) {
                    domains.add(matcher.group(1));
                }
                if (LanguageLoader.isLanguageFile(filePath)) {
                    languageFiles.add(filePath);
                }
            }
            // 语言文件一次性收集后加载（替换原先在遍历循环内逐条 getEntry 查找）
            LanguageLoader.readLanguageFiles(zipFile, languageFiles);
            for (String domain : domains) {
                MaidPackLoader.loadPack(accessor, domain);
                ChairPackLoader.loadPack(accessor, domain);
                CustomSoundLoader.loadSoundPack(zipFile, domain);
            }
        } catch (IOException ioException) {
            LOGGER.error(MARKER, "Failed to read custom pack zip {}", file.getName(), ioException);
        }
    }
}
