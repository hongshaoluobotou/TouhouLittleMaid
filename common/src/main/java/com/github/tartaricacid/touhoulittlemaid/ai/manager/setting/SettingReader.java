package com.github.tartaricacid.touhoulittlemaid.ai.manager.setting;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.google.common.collect.Maps;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class SettingReader {
    private static final String SETTING_FOLDER_NAME = "settings";
    private static final Path SETTINGS_FOLDER = com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().getConfigDir().resolve(TouhouLittleMaid.MOD_ID).resolve(SETTING_FOLDER_NAME);
    private static final Map<String, CharacterSetting> SETTINGS = Maps.newHashMap();
    private static final String YAML = ".yml";

    public static void clear() {
        SETTINGS.clear();
    }

    public static void reloadSettings() {
        if (!Files.exists(SETTINGS_FOLDER)) {
            try {
                Files.createDirectories(SETTINGS_FOLDER);
            } catch (IOException e) {
                TouhouLittleMaid.LOGGER.error("Failed to create settings folder", e);
            }
        }
        // 配置文件里可以读 8 层
        try {
            readConfigSetting(SETTINGS_FOLDER, 8);
        } catch (IOException e) {
            TouhouLittleMaid.LOGGER.error("Failed to read settings file", e);
        }
    }

    public static void readCustomPack(Path rootPath, String domain) {
        Path folder = rootPath.resolve("assets").resolve(domain).resolve(SETTING_FOLDER_NAME);
        if (!folder.toFile().isDirectory()) {
            return;
        }
        try {
            // 模型包里只能读一层
            readConfigSetting(folder, 1);
        } catch (IOException e) {
            TouhouLittleMaid.LOGGER.error("Failed to read settings from {}", folder, e);
        }
    }

    // 旧签名（无 entries）：每次都 zipFile.entries() 整包重扫一遍，D 个 domain 就是 O(D·n)，
    // 在 ServerCustomPackReader.readZip 里对该 zip 反复调用即放大为整包重复扫描（同 CustomPackReader 旧病）。
    // 现在由调用方在首遍遍历时把该 domain 的 settings 条目归类好一次性传入，改为 O(n) 单次扫描。
    // 接收调用方已归类好的 entries，避免重复整包扫描（旧实现在每 domain 内又 zipFile.entries() 整包重扫一遍，
    // D 个 domain 即 O(D·n)；现在由 ServerCustomPackReader 在首遍遍历中按 domain 归类后一次性传入，O(n) 单次扫描）。
    public static void readCustomPack(ZipFile zipFile, String domain, List<ZipEntry> entries) {
        for (ZipEntry entry : entries) {
            String entryName = entry.getName();
            TouhouLittleMaid.LOGGER.debug("Loading settings from {}", entryName);
            try (InputStream inputStream = zipFile.getInputStream(entry)) {
                CharacterSetting setting = new CharacterSetting(inputStream);
                setting.getModelId().forEach(id -> SETTINGS.put(id, setting));
            } catch (Exception e) {
                TouhouLittleMaid.LOGGER.error("Failed to read settings from {}", entryName, e);
            }
        }
    }

    private static void readConfigSetting(Path settingFolder, int maxDepth) throws IOException {
        Files.walkFileTree(settingFolder, EnumSet.noneOf(FileVisitOption.class), maxDepth, new SimpleFileVisitor<>() {
            @Override
            @NotNull
            public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attributes) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.endsWith(YAML)) {
                    try {
                        CharacterSetting setting = new CharacterSetting(file.toFile());
                        setting.getModelId().forEach(id -> SETTINGS.put(id, setting));
                    } catch (Exception e) {
                        TouhouLittleMaid.LOGGER.error("Failed to read settings from {}", file, e);
                    }
                }
                return super.visitFile(file, attributes);
            }
        });
    }

    public static Optional<CharacterSetting> getSetting(@NotNull String name) {
        return Optional.ofNullable(SETTINGS.get(name));
    }

    public static Set<String> getAllSettingKeys() {
        return SETTINGS.keySet();
    }

    public static Path getSettingsFolder() {
        return SETTINGS_FOLDER;
    }
}
