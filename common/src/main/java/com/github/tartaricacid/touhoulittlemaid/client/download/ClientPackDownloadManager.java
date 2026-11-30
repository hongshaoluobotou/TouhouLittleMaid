package com.github.tartaricacid.touhoulittlemaid.client.download;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.config.ServerConfig;
import com.github.tartaricacid.touhoulittlemaid.util.HttpUtil;
import com.github.tartaricacid.touhoulittlemaid.util.ZipFileCheck;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;

import java.io.File;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 依据服务端配置，下载客户端模型包
 */
public class ClientPackDownloadManager {
    /**
     * 缓存的配置文件哈希值，用于判断客户端是否需要更新
     */
    private static int CACHE_CONFIG_HASH = 0;

    public static void downloadClientPack() {
        List<String> downloadList = List.copyOf(ServerConfig.CLIENT_PACK_DOWNLOAD_URLS.get());
        // 先计算哈希值
        int hashCurrent = hashDownloadList(downloadList);
        // 对比前后哈希值，判断是否需要更新
        if (CACHE_CONFIG_HASH != hashCurrent) {
            // 先清理，把服务端文件从内存中全清干净
            CustomPackLoader.reloadPacks();
            // 然后尝试加载服务端需要下载的文件
            downloadAllPack(downloadList);
            // 更新缓存的哈希值
            CACHE_CONFIG_HASH = hashCurrent;
        }
    }

    private static void downloadAllPack(List<String> downloadList) {
        downloadList.forEach(urlText -> {
            if (StringUtils.isBlank(urlText)) {
                return;
            }
            download(urlText);
        });
    }

    @SuppressWarnings("all")
    private static void download(String urlText) {
        Proxy proxy = Minecraft.getInstance().getProxy();
        try {
            URL url = URI.create(urlText).toURL();
            String fileName = FilenameUtils.getName(url.getPath());
            File packFile = InfoGetManager.getPackFolder().resolve(fileName).toFile();
            downloadPack(url, packFile, proxy);
        } catch (MalformedURLException e) {
            TouhouLittleMaid.LOGGER.error("Invalid custom pack download URL: {}", urlText, e);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void downloadPack(URL url, File packFile, Proxy proxy) {
        String fileName = packFile.getName();
        // 向游戏内玩家发送我们正在下载的提示
        InfoGetManager.sendDownloadMessage(Component.translatable("gui.touhou_little_maid.resources_download.state.downloading", fileName));
        // 开始计时
        StopWatch stopWatch = StopWatch.createStarted();
        // 异步下载
        CompletableFuture downloader = HttpUtil.downloadTo(packFile, url, InfoGetManager.getDownloadHeaders(), InfoGetManager.getPackMaxFileSize(), null, proxy);
        downloader.thenRun(() -> {
            // 不变量：成功/失败/异常任一路径都至少打一条 INFO/ERROR 日志，绝不静默卡死。
            try {
                InfoGetManager.safeStop(stopWatch);
                InfoGetManager.sendDownloadMessage(Component.translatable("gui.touhou_little_maid.resources_download.state.downloaded", fileName, stopWatch.getTime(TimeUnit.MILLISECONDS) / 1000.0));
                reloadPack(packFile);
            } catch (Throwable t) {
                // thenRun 内部异常也要留痕，避免「下载成功却卡在下载中」无日志可查
                TouhouLittleMaid.LOGGER.error("Unexpected error during download completion of custom pack {}", fileName, t);
            }
        }).exceptionally(error -> {
            // 不变量：异常路径至少一条 ERROR 日志；safeStop 幂等停表，避免二次 stop 抛 IllegalStateException 自爆。
            InfoGetManager.safeStop(stopWatch);
            TouhouLittleMaid.LOGGER.error("Failed to download pack file {}, possibly due to network issues", fileName, error);
            return null;
        });
    }

    private static void reloadPack(File packFile) {
        String fileName = packFile.getName();
        // 关键修复：与服务端配置推送的客户端模型包同样会触发纹理/gecko 注册，必须在主线程（渲染线程）执行。
        // 此处 from 下载线程直接调用会触发 Renderpearl 的渲染线程断言/死锁，故整体挪到主线程。
        Minecraft.getInstance().execute(() -> {
            try {
                // 检查下载文件是否为完整 ZIP 文件
                if (ZipFileCheck.isZipFile(packFile)) {
                    CustomPackLoader.readModelFromZipFile(packFile);
                    TouhouLittleMaid.LOGGER.debug("Client custom pack {} loaded on main thread", fileName);
                } else {
                    TouhouLittleMaid.LOGGER.error("{} file is corrupt and cannot be loaded.", fileName);
                }
            } catch (Throwable t) {
                // 任何失败都打印完整堆栈，避免「下载成功却用不了」难以诊断
                TouhouLittleMaid.LOGGER.error("Failed to load custom pack file {}", fileName, t);
            }
        });
    }

    private static int hashDownloadList(List<String> downloadList) {
        int[] hash = new int[]{0};
        downloadList.stream().filter(StringUtils::isNoneBlank).forEach(entry -> hash[0] += entry.hashCode());
        return hash[0];
    }
}