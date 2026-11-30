package com.github.tartaricacid.touhoulittlemaid.client.download;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.client.download.pojo.DownloadInfo;
import com.github.tartaricacid.touhoulittlemaid.client.download.pojo.DownloadStatus;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.info.ServerCustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.util.HttpUtil;
import com.github.tartaricacid.touhoulittlemaid.util.ZipFileCheck;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.reflect.TypeToken;
import com.mojang.util.UndashedUuid;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author TartaricAcid
 * @date 2020/1/12 15:32
 **/
public class InfoGetManager {
    /**
     * 线路 1，PCL 作者宅魂 Kill 提供的 CDN
     */
    private static final String ROOT_URL = "https://tlmdl.cfpa.team/";
    private static final String INFO_JSON_URL = ROOT_URL + "info.json";
    /**
     * 线路 2，原文件地址
     */
    private static final String ROOT_URL_BACKUP = "http://tlm.cfpa.team:29434/";
    private static final String INFO_JSON_URL_BACKUP = ROOT_URL_BACKUP + "info.json";
    /**
     * info 文件最大允许 1M
     */
    private static final int INFO_MAX_FILE_SIZE = 1024 * 1024;
    /**
     * 模型文件最大只允许 25M，MOJANG 最大允许的下载上限也是这个大小
     */
    private static final int PACK_MAX_FILE_SIZE = 25 * 1024 * 1024;

    private static final Path ROOT_FOLDER = getRootPath();
    private static final Path INFO_JSON_FILE = ROOT_FOLDER.resolve("info.json");
    private static final Path PACK_FOLDER = ROOT_FOLDER.resolve("file");
    public static List<DownloadInfo> DOWNLOAD_INFO_LIST_ALL = Lists.newArrayList();
    public static List<DownloadInfo> DOWNLOAD_INFO_LIST_MAID = Lists.newArrayList();
    public static List<DownloadInfo> DOWNLOAD_INFO_LIST_CHAIR = Lists.newArrayList();
    public static List<DownloadInfo> DOWNLOAD_INFO_LIST_SOUND = Lists.newArrayList();
    public static Statue STATUE = Statue.FIRST;
    private static boolean USE_BACKUP_URL = false;
    /**
     * 在途下载集合：downloadPack 开始 add、终态（已下载/未下载）remove。
     * 用于 checkDownloadInfo 区分「正在下载」与「卡死的 DOWNLOADING 残留态」，
     * 避免把正在进行的下载误判为已完成，或把残留死态永久保留。
     */
    private static final Set<String> IN_FLIGHT_DOWNLOADS = Sets.newConcurrentHashSet();

    public static Map<String, String> getDownloadHeaders() {
        Map<String, String> map = Maps.newHashMap();
        User user = Minecraft.getInstance().getUser();
        WorldVersion currentVersion = SharedConstants.getCurrentVersion();

        map.put("X-Minecraft-Username", user.getName());
        map.put("X-Minecraft-UUID", UndashedUuid.toString(user.getProfileId()));
        map.put("X-Minecraft-Version", currentVersion.name());
        map.put("X-Minecraft-Version-ID", currentVersion.id());
        map.put("X-NeoForge-Version", Platform.get().getPlatformVersion());
        map.put("X-TLM-Version", Platform.get().getModVersion(TouhouLittleMaid.MOD_ID).orElse("unknown"));
        map.put("User-Agent", "Minecraft Java/" + currentVersion.name());

        return map;
    }

    public static void checkInfoJsonFile() {
        // 如果文件夹不存在，首先创建文件夹
        if (!ROOT_FOLDER.toFile().isDirectory()) {
            try {
                Files.createDirectories(ROOT_FOLDER);
            } catch (IOException ioe) {
                ioe.fillInStackTrace();
                return;
            }
        }

        // 开始下载 info 文件
        File infoJsonFile = INFO_JSON_FILE.toFile();
        try {
            downloadInfoJson(infoJsonFile);
        } catch (IOException e) {
            e.fillInStackTrace();
        }
    }

    public static String getFileMd5(File file) {
        String md5 = StringUtils.EMPTY;
        // 文件不存在，返回空字符串
        if (!file.isFile()) {
            return md5;
        }
        try (FileInputStream stream = new FileInputStream(file)) {
            md5 = DigestUtils.md5Hex(stream);
        } catch (IOException e) {
            e.fillInStackTrace();
        }
        return md5;
    }

    @SuppressWarnings("all")
    private static Path getRootPath() {
        Path configPath = null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.gameDirectory != null) {
            URI gameUri = minecraft.gameDirectory.toURI();
            configPath = Paths.get(gameUri).resolve("config");
        } else {
            configPath = Paths.get("./").resolve("config");
        }
        return configPath.resolve(TouhouLittleMaid.MOD_ID);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void downloadInfoJson(File infoJsonFile) throws IOException {
        Proxy proxy = Minecraft.getInstance().getProxy();
        // 线路 1
        URL infoJsonUrl = URI.create(INFO_JSON_URL).toURL();
        // 线路 2
        URL infoJsonUrlBackup = URI.create(INFO_JSON_URL_BACKUP).toURL();

        // 先计算一次 info 文件 MD5，用于检查是否更新过
        String md5Previous = getFileMd5(infoJsonFile);

        // 开始异步下载文件
        // HttpUtil 自带文件比对功能，所以不需要再次验证 MD5 了
        CompletableFuture downloader = HttpUtil.downloadTo(infoJsonFile, infoJsonUrl, getDownloadHeaders(), INFO_MAX_FILE_SIZE, null, proxy);
        downloader.exceptionallyCompose(error -> {
            // 如果线路 1 出现异常，尝试线路 2 下载
            TouhouLittleMaid.LOGGER.warn("Line 1 is inaccessible, try to use line 2");
            USE_BACKUP_URL = true;
            return HttpUtil.downloadTo(infoJsonFile, infoJsonUrlBackup, getDownloadHeaders(), INFO_MAX_FILE_SIZE, null, proxy);
        }).thenRun(() -> {
            // 如果成功，那么加载 info 文件
            loadInfoJson(infoJsonFile);
            TouhouLittleMaid.LOGGER.info("The download info file was successfully updated and loaded");
            // 再次计算 info 文件 MD5
            String md5Current = getFileMd5(infoJsonFile);
            // 比对前后 MD5 大小，用来判断是否更新过，用于游戏内提示
            if (StringUtils.isBlank(md5Previous) || StringUtils.isBlank(md5Current)) {
                return;
            }
            if (md5Previous.equals(md5Current)) {
                STATUE = Statue.NOT_UPDATE;
            } else {
                STATUE = Statue.UPDATE;
            }
        }).exceptionally(error -> {
            // 异常，打印完整堆栈，方便后续诊断（此前只打一句话把异常整个吞掉，无法定位真实失败原因）
            TouhouLittleMaid.LOGGER.error("Failed to download info file, possibly due to network issues", error);
            return null;
        });
    }

    private static void loadInfoJson(File infoJsonFile) {
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(infoJsonFile), StandardCharsets.UTF_8)) {
            // 下载信息进行读取加载
            DOWNLOAD_INFO_LIST_ALL = CustomPackLoader.GSON.fromJson(reader, new TypeToken<List<DownloadInfo>>() {
            }.getType());
            // 关键修复：分类列表此前只 add 从不 clear，loadInfoJson 若被调用第二次（例如网络重试后重新解析）
            // 会导致分类列表翻倍、GUI 列表重复。每次重新解析前先把旧分类清空，再重新归类。
            DOWNLOAD_INFO_LIST_MAID.clear();
            DOWNLOAD_INFO_LIST_CHAIR.clear();
            DOWNLOAD_INFO_LIST_SOUND.clear();
            DOWNLOAD_INFO_LIST_ALL.forEach(DownloadInfo::decorate);
            // 下载信息分类，用于游戏内显示
            DOWNLOAD_INFO_LIST_ALL.forEach(downloadInfo -> {
                if (downloadInfo.hasType(DownloadInfo.TypeEnum.MAID)) {
                    DOWNLOAD_INFO_LIST_MAID.add(downloadInfo);
                }
                if (downloadInfo.hasType(DownloadInfo.TypeEnum.CHAIR)) {
                    DOWNLOAD_INFO_LIST_CHAIR.add(downloadInfo);
                }
                if (downloadInfo.hasType(DownloadInfo.TypeEnum.SOUND)) {
                    DOWNLOAD_INFO_LIST_SOUND.add(downloadInfo);
                }
            });
        } catch (IOException e) {
            e.fillInStackTrace();
        }
    }

    /**
     * 客户端启动时调用，检查并更新下载信息文件
     */
    public static void onClientSetup() {
        checkInfoJsonFile();
    }

    public static void downloadPack(DownloadInfo info) {
        try {
            String fileName = info.getFileName();
            if (fileName == null || fileName.isBlank() || fileName.equals(".") || fileName.equals("..")
                    || fileName.contains("/") || fileName.contains("\\")) {
                throw new IllegalArgumentException("Invalid model pack filename: " + fileName);
            }
            Proxy proxy = Minecraft.getInstance().getProxy();
            // 状态设置为下载
            info.setStatus(DownloadStatus.DOWNLOADING);
            // 标记该包进入在途下载集合（终态时移除），供 checkDownloadInfo 区分进行中与死态
            IN_FLIGHT_DOWNLOADS.add(info.getFileName());
            // 依据先前情况，选择线路
            String rootUrl = USE_BACKUP_URL ? ROOT_URL_BACKUP : ROOT_URL;
            URL url = URI.create(rootUrl).resolve(info.getUrl()).toURL();
            // 文件先下载到缓存文件夹，然后才复制到模型文件夹中
            File fileInTlmModel = CustomPackLoader.PACK_FOLDER.resolve(info.getFileName()).toFile();
            File fileInCache = PACK_FOLDER.resolve(info.getFileName()).toFile();
            // 缓存文件不存在，或者需要更新
            if (!fileInCache.isFile() || FileUtils.checksumCRC32(fileInCache) != info.getChecksum()) {
                downloadPack(info, fileInCache, url, proxy, fileInTlmModel);
            } else {
                // 存在？那就直接复制加载即可（加载已挪到主线程，完成/失败都会回写状态）
                reloadPack(info, fileInCache, fileInTlmModel);
            }
        } catch (IOException | IllegalArgumentException e) {
            // 入口异常：终态兜底，确保状态不被卡在 DOWNLOADING
            if (info.getFileName() != null) {
                IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
            }
            info.setStatus(DownloadStatus.NOT_DOWNLOAD);
            TouhouLittleMaid.LOGGER.error("Failed to start download for pack {}", info.getFileName(), e);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void downloadPack(DownloadInfo info, File fileInCache, URL url, Proxy proxy, File fileInTlmModel) {
        // 向游戏内玩家发送我们正在下载的提示
        sendDownloadMessage(Component.translatable("gui.touhou_little_maid.resources_download.state.downloading", info.getFileName()));
        // 开始计时
        StopWatch stopWatch = StopWatch.createStarted();
        // 异步下载
        CompletableFuture downloader = HttpUtil.downloadTo(fileInCache, url, getDownloadHeaders(), PACK_MAX_FILE_SIZE, info, proxy);
        downloader.thenRun(() -> {
            // 不变量：任何路径（成功/失败/异常）都必须满足 (a) 状态落终态 (b) IN_FLIGHT 清理 (c) 至少一条 INFO/ERROR 日志。
            // 此 try 保证即便 thenRun 内部（含主线程加载）异常，也能回退状态、清理在途集合并打印完整堆栈，绝不静默卡死。
            try {
                safeStop(stopWatch);
                sendDownloadMessage(Component.translatable("gui.touhou_little_maid.resources_download.state.downloaded", info.getFileName(), stopWatch.getTime(TimeUnit.MILLISECONDS) / 1000.0));
                // 可观测化：确认 reloadPack 调用确实发生（紧接调用前后各一条 INFO，断在哪一环一目了然）
                TouhouLittleMaid.LOGGER.info("Download pack {} download completed, about to call reloadPack", info.getFileName());
                reloadPack(info, fileInCache, fileInTlmModel);
                TouhouLittleMaid.LOGGER.info("Download pack {} reloadPack invoked", info.getFileName());
            } catch (Throwable t) {
                IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
                info.setStatus(DownloadStatus.NOT_DOWNLOAD);
                TouhouLittleMaid.LOGGER.error("Unexpected error during download completion of pack {}", info.getFileName(), t);
            }
        }).exceptionally(error -> {
            // 不变量：异常路径同样 (a)(b)(c) 三件套齐全。safeStop 幂等停表，避免二次 stop 抛 IllegalStateException 自爆；
            // finally 保证「清理在途集合 + 状态回退」最终必然执行（不再依赖可能抛死的处理器首行代码）。
            try {
                safeStop(stopWatch);
                TouhouLittleMaid.LOGGER.error("Failed to download pack file {}, possibly due to network issues", info.getFileName(), error);
            } finally {
                IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
                info.setStatus(DownloadStatus.NOT_DOWNLOAD);
            }
            return null;
        });
    }

    private static void reloadPack(DownloadInfo info, File fileInCache, File fileInTlmModel) {
        // 关键修复：加载模型包会触发纹理注册（TextureManager.registerAndLoad → RenderSystem.getDevice().createTexture）
        // 与 gecko 模型注册，这两类 GPU 操作在 MC 26.3 的 Renderpearl 下只能在渲染线程（主线程）执行。
        // 当前 reloadPack 处于 HttpUtil 的下载线程（daemon），非渲染线程调用 GL 会死锁或抛
        // IllegalStateException("Rendersystem called from wrong thread")，而原 catch(IOException) 把该异常整个吞掉，
        // 导致 setStatus 永不执行、按钮永远停在「下载中」。这里把「复制+加载」这段整体挪到主线程执行。
        var minecraft = Minecraft.getInstance();
        StopWatch stepWatch = StopWatch.createStarted();
        // 可观测化：主线程任务入队时即打 INFO（用户控制台是 INFO 级，DEBUG 看不见），一眼确认「调用发生了」。
        TouhouLittleMaid.LOGGER.info("Download pack {} load task queued", info.getFileName());
        minecraft.execute(() -> {
            // 可观测化：任务真正开始执行时打 INFO，并带线程名，确认确实跑在主线程。
            TouhouLittleMaid.LOGGER.info("Download pack {} load task started on thread {}", info.getFileName(), Thread.currentThread().getName());
            StopWatch loadWatch = StopWatch.createStarted();
            try {
                // 1/3 校验 ZIP 完整性
                if (!ZipFileCheck.isZipFile(fileInCache)) {
                    IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
                    info.setStatus(DownloadStatus.NOT_DOWNLOAD);
                    TouhouLittleMaid.LOGGER.error("{} file is corrupt and cannot be loaded.", info.getFileName());
                    return;
                }
                TouhouLittleMaid.LOGGER.debug("Download pack {} ZIP checked, cost {} ms", info.getFileName(), loadWatch.getTime(TimeUnit.MILLISECONDS));
                loadWatch.reset();
                loadWatch.start();

                // 2/3 复制到模型文件夹
                Files.copy(fileInCache.toPath(), fileInTlmModel.toPath(), StandardCopyOption.REPLACE_EXISTING);
                TouhouLittleMaid.LOGGER.debug("Download pack {} copied to model folder, cost {} ms", info.getFileName(), loadWatch.getTime(TimeUnit.MILLISECONDS));
                loadWatch.reset();
                loadWatch.start();

                // 3/3 在主线程加载模型/纹理/动画（此处若卡住必然是 GL 线程约束或资源解析问题，见上方说明）
                CustomPackLoader.readModelFromZipFile(fileInTlmModel);
                TouhouLittleMaid.LOGGER.debug("Download pack {} client model loaded, cost {} ms", info.getFileName(), loadWatch.getTime(TimeUnit.MILLISECONDS));
                loadWatch.reset();
                loadWatch.start();

                // 只把刚下载完这一个包增量并入服务端模型表，不再全量重扫整个文件夹。
                // 全量重扫会在「启动 / /tlm pack reload 命令 / 删包 / 更包」场景由 reloadPacks() 完成，
                // 这里只要新增语义，增量足矣，避免 N 个已装包因再来一个包而被反复全量读取（"Can't keep up" 根因）。
                ServerCustomPackLoader.reloadPack(fileInTlmModel);
                TouhouLittleMaid.LOGGER.debug("Download pack {} server model reloaded, cost {} ms", info.getFileName(), loadWatch.getTime(TimeUnit.MILLISECONDS));

                IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
                info.setStatus(DownloadStatus.DOWNLOADED);
                TouhouLittleMaid.LOGGER.info("Download pack {} finished loading, total {} ms", info.getFileName(), stepWatch.getTime(TimeUnit.MILLISECONDS));
            } catch (Throwable t) {
                // 任何失败（含非 IOException 的 IllegalStateException、资源解析异常等）都落到终态并打印完整堆栈，
                // 绝不再吞异常导致按钮卡死在「下载中」无法自解释。
                IN_FLIGHT_DOWNLOADS.remove(info.getFileName());
                info.setStatus(DownloadStatus.NOT_DOWNLOAD);
                TouhouLittleMaid.LOGGER.error("Failed to load pack file {} after download", info.getFileName(), t);
            }
        });
    }

    public static void sendDownloadMessage(MutableComponent component) {
        // 聊天消息本质是 UI（ChatComponent.addMessage 会访问拆分行/宽度/是否聚焦等 GUI 状态），
        // 26.3 线程约束下只能由渲染线程（主线程）调用。此处统一经 Minecraft.execute 投递：
        // 若当前已在主线程，execute 会内联立即执行；若在下载线程则入队主线程执行后返回，
        // 因此调用方（下载线程）绝不会因 GUI 状态访问而抛异常、卡死在 reloadPack 之前。
        Minecraft.getInstance().execute(() -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                player.sendSystemMessage(component);
            }
        });
    }

    /**
     * 安全停表：commons-lang3 的 StopWatch 在已停止状态下再次 stop 会抛 IllegalStateException，
     * 而 thenRun 与 exceptionally 两条路径都可能执行到 stop，二次 stop 会让 exceptionally 处理器自爆、
     * 导致 IN_FLIGHT 清理/状态回退/日志全部不执行（即「下载完成卡下载中」的根因之一）。
     * 这里用 isStopped 判断做到幂等停表。
     */
    public static void safeStop(StopWatch stopWatch) {
        if (!stopWatch.isStopped()) {
            stopWatch.stop();
        }
    }

    public static List<DownloadInfo> getTypedDownloadInfoList(DownloadInfo.TypeEnum typeEnum) {
        return switch (typeEnum) {
            case CHAIR -> DOWNLOAD_INFO_LIST_CHAIR;
            case SOUND -> DOWNLOAD_INFO_LIST_SOUND;
            default -> DOWNLOAD_INFO_LIST_MAID;
        };
    }

    public static int getPackMaxFileSize() {
        return PACK_MAX_FILE_SIZE;
    }

    public static Path getPackFolder() {
        return PACK_FOLDER;
    }

    /**
     * 判断指定包是否正在下载途中（downloadPack 已 add、终态尚未 remove）。
     * 供 ModelDownloadGui.checkDownloadInfo 区分「进行中的下载」与「卡死的 DOWNLOADING 残留态」。
     */
    public static boolean isPackInFlight(String fileName) {
        return IN_FLIGHT_DOWNLOADS.contains(fileName);
    }

    public enum Statue {
        FIRST, UPDATE, NOT_UPDATE
    }
}
