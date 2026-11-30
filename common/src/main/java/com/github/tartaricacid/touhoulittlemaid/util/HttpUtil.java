package com.github.tartaricacid.touhoulittlemaid.util;

import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProgressListener;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class HttpUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ThreadFactory THREAD_FACTORY = new ThreadFactoryBuilder()
            .setDaemon(true).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER))
            .setNameFormat("TLM Downloader %d").build();
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool(THREAD_FACTORY);
    private static final ListeningExecutorService DOWNLOAD_EXECUTOR = MoreExecutors.listeningDecorator(EXECUTOR_SERVICE);

    private HttpUtil() {
    }

    public static CompletableFuture<?> downloadTo(File saveFile, URL packUrl, Map<String, String> requestProperties, int maxSize, @Nullable ProgressListener listener, Proxy proxy) {
        // stopListener 幂等调用 ProgressListener.stop()：DownloadInfo.stop 本身只是把 downloadProgress 置 -1 是幂等的，
        // 这里再包一层 try-catch，防止任何偶发异常（极端情况下 stop 内部二次抛错）把正常/异常收尾链路打断。
        final java.util.function.Consumer<ProgressListener> stopListener = (l) -> {
            if (l != null) {
                try {
                    l.stop();
                } catch (Throwable ignored) {
                }
            }
        };
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection connection = null;
            InputStream inputStream = null;
            OutputStream outputStream = null;
            if (listener != null) {
                listener.progressStart(Component.translatable("resourcepack.downloading"));
                listener.progressStage(Component.translatable("resourcepack.requesting"));
            }

            try {
                try {
                    byte[] bytes = new byte[4096];
                    connection = (HttpURLConnection) packUrl.openConnection(proxy);
                    connection.setInstanceFollowRedirects(true);
                    // 关键修复：此前未设连接/读取超时，网络半死时 HttpURLConnection 会永久阻塞下载线程、
                    // 无日志、按钮卡在「下载中」。参考原版 realms Request 的取值设置连接与读取超时。
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(60000);
                    long fileSize = 0;
                    float requestSize = (float) requestProperties.entrySet().size();

                    for (Map.Entry<String, String> entry : requestProperties.entrySet()) {
                        connection.setRequestProperty(entry.getKey(), entry.getValue());
                        if (listener != null) {
                            listener.progressStagePercentage((int) (++fileSize / requestSize * 100.0F));
                        }
                    }

                    inputStream = connection.getInputStream();
                    requestSize = (float) connection.getContentLength();
                    int contentLength = connection.getContentLength();
                    if (listener != null) {
                        listener.progressStage(Component.translatable("resourcepack.progress", String.format(Locale.ROOT, "%.2f", requestSize / 1000.0F / 1000.0F)));
                    }

                    // 长度相同不代表内容相同：目录更新或 CRC 已失败的缓存也必须重新下载。
                    if (saveFile.getParentFile() != null) {
                        saveFile.getParentFile().mkdirs();
                    }

                    outputStream = new DataOutputStream(new FileOutputStream(saveFile));
                    fileSize = 0;
                    if (maxSize > 0 && requestSize > (float) maxSize) {
                        stopListener.accept(listener);
                        throw new IOException("Filesize is bigger than maximum allowed (file is " + fileSize + ", limit is " + maxSize + ")");
                    }

                    int readSize;
                    while ((readSize = inputStream.read(bytes)) >= 0) {
                        fileSize += readSize;
                        if (listener != null) {
                            listener.progressStagePercentage((int) (fileSize / requestSize * 100.0F));
                        }

                        if (maxSize > 0 && fileSize > maxSize) {
                            stopListener.accept(listener);
                            throw new IOException("Filesize was bigger than maximum allowed (got >= " + fileSize + ", limit was " + maxSize + ")");
                        }

                        if (Thread.interrupted()) {
                            LOGGER.error("INTERRUPTED");
                            stopListener.accept(listener);
                            // 关键修复：此前 return null 把中断伪装成成功，下游 thenRun 状态机（置为 DOWNLOADED）
                            // 会错误地认为下载完成，导致「下载中断却显示已下载/卡死」。改为抛 CompletionException，
                            // 与失败语义一致，让 exceptionally 分支正常闭环。
                            throw new java.util.concurrent.CompletionException(new InterruptedException("Download interrupted"));
                        }

                        outputStream.write(bytes, 0, readSize);
                    }

                    if (contentLength >= 0 && fileSize != contentLength) {
                        throw new IOException("Incomplete download: expected " + contentLength + " bytes, got " + fileSize);
                    }
                    stopListener.accept(listener);
                    // 正常下载完成：返回 null 表示成功，调用方 thenRun 继续走加载流程
                    return null;
                } catch (Throwable throwable) {
                    LOGGER.error("Failed to download file {}", saveFile.getName(), throwable);
                    if (connection != null && connection.getErrorStream() != null) {
                        try (InputStream errorStream = connection.getErrorStream()) {
                            LOGGER.error("HTTP response error: {}", IOUtils.toString(errorStream, StandardCharsets.UTF_8));
                        } catch (IOException ioexception) {
                            LOGGER.error("Failed to read response from server");
                        }
                    }
                    stopListener.accept(listener);
                    // 关键修复：把异常重新抛出，让 CompletableFuture 以异常方式结束。
                    // 此前这里 return null 把异常整个吞掉，导致调用方的 exceptionally 状态机（置为 NOT_DOWNLOAD）永不触发，
                    // 进度条走满却一直停在「下载中」。现在用 CompletionException 包裹后重新抛出，使下游状态机正常闭环。
                    throw new java.util.concurrent.CompletionException(throwable);
                }
            } finally {
                IOUtils.closeQuietly(inputStream);
                IOUtils.closeQuietly(outputStream);
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }, DOWNLOAD_EXECUTOR);
    }
}
