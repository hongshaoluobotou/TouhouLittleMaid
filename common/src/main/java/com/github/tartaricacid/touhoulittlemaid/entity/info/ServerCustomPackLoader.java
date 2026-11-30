package com.github.tartaricacid.touhoulittlemaid.entity.info;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.SettingReader;
import com.github.tartaricacid.touhoulittlemaid.entity.info.models.ServerChairModels;
import com.github.tartaricacid.touhoulittlemaid.entity.info.models.ServerMaidModels;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierAdapter;
import com.github.tartaricacid.touhoulittlemaid.util.ZipFileCheck;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.time.StopWatch;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class ServerCustomPackLoader {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Identifier.class, new IdentifierAdapter())
            .create();

    public static final ServerMaidModels SERVER_MAID_MODELS = ServerMaidModels.getInstance();

    public static final ServerChairModels SERVER_CHAIR_MODELS = ServerChairModels.getInstance();

    public static final Path PACK_FOLDER = com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().getGameDir().resolve("tlm_custom_pack");

    // 全量重载：清空全局表后重扫整个文件夹。
    // 用于启动、/tlm pack reload 命令、删包/更包等需要保证「无残留脏数据」的场景。
    // 加了耗时 INFO 日志（可观测化）：用户进服瞬间若见 "Can't keep up"，
    // 可凭此日志判断是否为全量重扫所致，以及耗时多少。
    public static void reloadPacks() {
        StopWatch watch = StopWatch.createStarted();
        SettingReader.clear();
        SERVER_MAID_MODELS.clearAll();
        SERVER_CHAIR_MODELS.clearAll();
        int packCount = ServerCustomPackReader.reload(PACK_FOLDER);
        // 配置目录里的用户预设优先于模型包内预设。全量清表后也必须恢复，
        // 否则 /tlm pack reload 或删除/更新任意模型包都会让用户预设消失。
        SettingReader.reloadSettings();
        long cost = watch.getTime(TimeUnit.MILLISECONDS);
        TouhouLittleMaid.LOGGER.info("Server custom pack full reload cost {} ms, {} packs", cost, packCount);
    }

    // 增量重载：只把一个 zip 的内容并入全局表，不清空。
    // 用于「又下载了一个包」的场景，把原本 O(全部 N 个包) 的全量重扫降到 O(单个包)，
    // 避免每下载一个包就重读所有包、把服务端 tick 拖垮（"Can't keep up"）。
    // 注意：增量不安全于「删除/覆盖」语义——旧 model id 不会从全局表清除，
    // 因此删包/更包仍走 reloadPacks() 全量，绝不残留脏数据。
    public static void reloadPack(File zip) {
        if (zip == null || !zip.isFile() || !zip.getName().endsWith(".zip")) {
            return;
        }
        try {
            if (ZipFileCheck.isZipFile(zip)) {
                StopWatch watch = StopWatch.createStarted();
                ServerCustomPackReader.readZip(zip);
                SettingReader.reloadSettings();
                TouhouLittleMaid.LOGGER.info("Server custom pack incremental load {} cost {} ms", zip.getName(), watch.getTime(TimeUnit.MILLISECONDS));
            } else {
                TouhouLittleMaid.LOGGER.error("{} file is corrupt and cannot be loaded.", zip.getName());
            }
        } catch (IOException ioException) {
            TouhouLittleMaid.LOGGER.error("Failed to inspect custom pack file {}", zip.getName(), ioException);
        }
    }
}
