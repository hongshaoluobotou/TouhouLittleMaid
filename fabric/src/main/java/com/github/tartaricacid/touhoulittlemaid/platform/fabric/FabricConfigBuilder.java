package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Fabric 端的配置构建器。
 *
 * <p>每个 {@code define*} 调用都会在 {@link FabricConfigStorage} 中以「当前路径」为键登记一个值对象，
 * 值的初始值从磁盘 JSON（若存在）读取，否则取默认值。{@code set} 写入内存 + 存储映射，{@code save}
 * 触发整文件落盘，从而保证「配置改了能保存」在 Fabric 端同样生效。
 *
 * <p>注意：每次 {@code Platform.createConfigBuilder(null)} 都会 new 一个 builder，但底层存储是单例，
 * 因此多次构建（例如 CommonConfig / ServerConfig 各构建一次）共享同一份磁盘数据。
 */
public final class FabricConfigBuilder implements IConfigBuilder {
    private final Map<String, IConfigValue<?>> values = new LinkedHashMap<>();
    private final List<String> path = new ArrayList<>();

    @Override
    public IConfigBuilder translation(String translationKey) {
        return this;
    }

    @Override
    public IConfigBuilder comment(String... comment) {
        return this;
    }

    @Override
    public IConfigBuilder push(String section) {
        this.path.add(section);
        return this;
    }

    @Override
    public IConfigBuilder pop() {
        if (!this.path.isEmpty()) {
            this.path.removeLast();
        }
        return this;
    }

    @Override
    public IConfigValue<Boolean> define(String path, boolean defaultValue) {
        return put(path, defaultValue);
    }

    @Override
    public IConfigValue<Integer> defineInRange(String path, int defaultValue, int min, int max) {
        return put(path, defaultValue, value -> value != null && value >= min && value <= max);
    }

    @Override
    public IConfigValue<Double> defineInRange(String path, double defaultValue, double min, double max) {
        return put(path, defaultValue, value -> value != null && Double.isFinite(value) && value >= min && value <= max);
    }

    @Override
    public IConfigValue<String> define(String path, String defaultValue) {
        return put(path, defaultValue);
    }

    @Override
    public IConfigValue<List<? extends String>> defineList(String path, List<String> defaultValue) {
        List<String> copy = new ArrayList<>(defaultValue);
        IConfigValue<List<? extends String>> value = new FabricConfigValue<>(fullPath(path), copy);
        this.values.put(fullPath(path), value);
        return value;
    }

    @Override
    public <E extends Enum<E>> IConfigValue<E> defineEnum(String path, E defaultValue) {
        return put(path, defaultValue);
    }

    private String fullPath(String path) {
        if (this.path.isEmpty()) {
            return path;
        }
        return String.join(".", this.path) + "." + path;
    }

    private <T> IConfigValue<T> put(String path, T defaultValue) {
        return put(path, defaultValue, value -> value != null);
    }

    private <T> IConfigValue<T> put(String path, T defaultValue, Predicate<T> validator) {
        IConfigValue<T> value = new FabricConfigValue<>(fullPath(path), defaultValue, validator);
        this.values.put(fullPath(path), value);
        return value;
    }

    private static final class FabricConfigValue<T> implements IConfigValue<T> {
        private final String key;
        private T value;
        private final T defaultValue;
        private final Predicate<T> validator;

        FabricConfigValue(String key, T defaultValue) {
            this(key, defaultValue, value -> value != null);
        }

        FabricConfigValue(String key, T defaultValue, Predicate<T> validator) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.validator = validator;
            Object stored = FabricConfigStorage.get().getOrDefault(key, defaultValue);
            // 枚举类型在 JSON 中以字符串保存，这里做名字还原；非法值回退默认值，避免坏档崩启动
            if (defaultValue instanceof Enum<?> && stored instanceof String s) {
                T restored = null;
                try {
                    @SuppressWarnings({"unchecked", "rawtypes"})
                    T candidate = (T) Enum.valueOf((Class<? extends Enum>) defaultValue.getClass(), s);
                    restored = candidate;
                } catch (IllegalArgumentException ignored) {
                }
                this.value = restored != null ? restored : defaultValue;
            } else {
                @SuppressWarnings("unchecked")
                T coerced = (T) FabricConfigStorage.coerce(stored, defaultValue);
                this.value = coerced;
            }
            if (!validator.test(this.value)) {
                this.value = defaultValue;
            }
        }

        @Override
        public T get() {
            return this.value;
        }

        @Override
        public void set(T value) {
            if (!validator.test(value)) {
                throw new IllegalArgumentException("Invalid value for config " + key + ": " + value);
            }
            this.value = value;
            FabricConfigStorage.get().put(key, value);
        }

        @Override
        public void save() {
            FabricConfigStorage.get().save();
        }

        @Override
        public T getDefault() {
            return this.defaultValue;
        }
    }
}
