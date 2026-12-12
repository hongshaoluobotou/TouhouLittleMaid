package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Fabric 端的配置持久化存储（单例）。
 *
 * <p>各配置项通过路径（例如 {@code maid.GlobalMaidSoundFrequency}）索引，统一落盘到一个 JSON 文件
 * {@code config/touhou_little_maid.json}。启动时懒加载一次，{@link #save()} 写回整个映射。
 *
 * <p>这是内存构建器与磁盘之间的桥梁：{@link FabricConfigBuilder} 定义的每个值都会把自身注册到本存储，
 * {@code set} 写入内存映射、{@code save} 触发整文件写回。
 */
public final class FabricConfigStorage {
    private static final Logger LOGGER = LoggerFactory.getLogger(FabricConfigStorage.class);
    private static final FabricConfigStorage INSTANCE = new FabricConfigStorage();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = "touhou_little_maid.json";
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, Object> values = new LinkedHashMap<>();
    private volatile boolean loaded = false;

    private FabricConfigStorage() {
    }

    public static FabricConfigStorage get() {
        return INSTANCE;
    }

    /**
     * 取得某个路径的已存储值；未存储时回退到默认值。
     */
    public Object getOrDefault(String path, Object defaultValue) {
        ensureLoaded();
        lock.readLock().lock();
        try {
            return values.getOrDefault(path, defaultValue);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 写入（更新）某个路径的当前值到内存映射。
     */
    public void put(String path, Object value) {
        ensureLoaded();
        lock.writeLock().lock();
        try {
            values.put(path, value);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 将内存中的全部配置写回磁盘 JSON 文件。
     */
    public void save() {
        ensureLoaded();
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        lock.readLock().lock();
        try {
            String json = GSON.toJson(values, MAP_TYPE);
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save Touhou Little Maid config to {}", file, e);
        } finally {
            lock.readLock().unlock();
        }
    }

    private void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (this) {
            if (loaded) {
                return;
            }
            Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
            if (Files.exists(file)) {
                try {
                    String json = Files.readString(file, StandardCharsets.UTF_8);
                    Map<String, Object> map = GSON.fromJson(json, MAP_TYPE);
                    if (map != null) {
                        values.putAll(map);
                    }
                } catch (IOException | JsonParseException e) {
                    LOGGER.error("Failed to load Touhou Little Maid config from {}", file, e);
                }
            }
            loaded = true;
        }
    }

    /**
     * 把 JSON 反序列化得到的值按目标类型做安全转型（Gson 会把数字读成 {@code Double}）。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object coerce(Object stored, Object defaultValue) {
        if (stored == null) {
            return defaultValue;
        }
        if (defaultValue instanceof Boolean) {
            return stored instanceof Boolean b ? b : defaultValue;
        }
        if (defaultValue instanceof Integer) {
            return stored instanceof Number n ? n.intValue() : defaultValue;
        }
        if (defaultValue instanceof Double) {
            return stored instanceof Number n ? n.doubleValue() : defaultValue;
        }
        if (defaultValue instanceof String) {
            return stored instanceof String s ? s : defaultValue;
        }
        if (defaultValue instanceof List) {
            // 大多数配置为字符串列表；食用后返还容器的旧配置使用二元字符串列表。
            return stored instanceof List<?> list && list.stream().allMatch(value -> value instanceof String
                    || value instanceof List<?> pair && pair.size() == 2 && pair.stream().allMatch(String.class::isInstance))
                    ? new java.util.ArrayList<>(list) : defaultValue;
        }
        // 枚举等其它类型在各自的 value 类中单独处理
        return stored;
    }
}
