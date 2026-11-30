package com.github.tartaricacid.touhoulittlemaid.entity.info;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.SettingReader;
import com.github.tartaricacid.touhoulittlemaid.util.ZipFileCheck;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.LOGGER;

final class ServerCustomPackReader {
    private static final Marker MARKER = MarkerManager.getMarker("ServerCustomPackReader");
    // 旧正则 ^assets/([\w.]+)/$ 只匹配目录条目，与 CustomPackReader 同样的静默不加载问题。
    // 改成匹配「assets/<domain>/...」的文件条目，并每个 domain 只加载一次。
    private static final Pattern DOMAIN = Pattern.compile("^assets/([a-z0-9_.-]+)/");
    private static final String SETTING_SUFFIX = ".yml";

    // 返回本次加载的包数量（用于全量重载的耗时/数量日志，便于定位 "Can't keep up" 是否源于此）。
    static int reload(Path packFolderPath) {
        File packFolder = packFolderPath.toFile();
        if (!packFolder.isDirectory()) {
            try {
                Files.createDirectories(packFolder.toPath());
            } catch (IOException e) {
                LOGGER.error(MARKER, "Failed to create custom pack directory {}", packFolder, e);
                return 0;
            }
        }
        return loadPacks(packFolder);
    }

    private static int loadPacks(File packFolder) {
        File[] files = packFolder.listFiles((dir, name) -> true);
        if (files == null) {
            return 0;
        }
        int count = 0;
        for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".zip")) {
                count++;
                try {
                    if (ZipFileCheck.isZipFile(file)) {
                        readZip(file);
                    } else {
                        TouhouLittleMaid.LOGGER.error("{} file is corrupt and cannot be loaded.", file.getName());
                    }
                } catch (IOException ioException) {
                    LOGGER.error(MARKER, "Failed to inspect custom pack file {}", file.getName(), ioException);
                }
            }
            if (file.isDirectory()) {
                count++;
                readFolder(file);
            }
        }
        return count;
    }

    static void readFolder(File root) {
        File[] domainFiles = root.toPath().resolve("assets").toFile().listFiles((dir, name) -> true);
        if (domainFiles == null) {
            return;
        }
        Path rootPath = root.toPath();
        for (File domainDir : domainFiles) {
            if (domainDir.isDirectory()) {
                String domain = domainDir.getName();
                ServerMaidModelPackLoader.load(rootPath, domain);
                ServerChairModelPackLoader.load(rootPath, domain);
                // 读取 AI 预设
                SettingReader.readCustomPack(rootPath, domain);
            }
        }
    }

    // 增量加载单个 zip：不清空全局表，只把该 zip 的内容并入。
    // 配合 ServerCustomPackLoader.reloadPack(File) 用于「又下载了一个包」的场景，
    // 把原本全量重扫所有包降到只读这一个包。
    static void readZip(File file) {
        try (ZipFile zipFile = new ZipFile(file)) {
            Enumeration<? extends ZipEntry> iteration = zipFile.entries();
            // 单次遍历同时收集 model 的 domain 与各 domain 的 settings 条目，
            // 之后每个 domain 只加载一次、每个 settings 条目也只读一次。
            // 旧实现 Settings 在遍历里对每个 domain 再调 readCustomPack(ZipFile, domain)，
            // 而该方法内部又 zipFile.entries() 整包重扫一遍，D 个 domain 就是 O(D·n)；
            // 现在 settings 条目在首遍遍历时按 domain 归类到 Map，O(n) 一次扫完。
            Set<String> domains = new LinkedHashSet<>();
            Map<String, List<ZipEntry>> settingEntries = new HashMap<>();
            while (iteration.hasMoreElements()) {
                ZipEntry entry = iteration.nextElement();
                String name = entry.getName();
                Matcher matcher = DOMAIN.matcher(name);
                if (matcher.find()) {
                    String domain = matcher.group(1);
                    domains.add(domain);
                    // 仅收集属于该 domain 的 settings 下的 yml 文件条目
                    if (!entry.isDirectory()
                            && name.startsWith("assets/" + domain + "/settings/")
                            && name.endsWith(SETTING_SUFFIX)) {
                        settingEntries.computeIfAbsent(domain, k -> new ArrayList<>()).add(entry);
                    }
                }
            }
            for (String domain : domains) {
                ServerMaidModelPackLoader.load(zipFile, domain);
                ServerChairModelPackLoader.load(zipFile, domain);
                // 读取 AI 预设（用已归类好的条目，不再整包重扫）
                SettingReader.readCustomPack(zipFile, domain, settingEntries.getOrDefault(domain, List.of()));
            }
        } catch (IOException ioException) {
            LOGGER.error(MARKER, "Failed to read custom pack zip {}", file.getName(), ioException);
        }
    }
}
