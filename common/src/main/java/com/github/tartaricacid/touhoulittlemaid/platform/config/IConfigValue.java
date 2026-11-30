package com.github.tartaricacid.touhoulittlemaid.platform.config;

import java.util.List;

/**
 * 跨加载器的配置值抽象。
 *
 * <p>NeoForge 端包装 {@code ModConfigSpec} 的值类型，Fabric 端使用一套等价的实现。
 */
public interface IConfigValue<T> {
    /**
     * @return 当前配置值
     */
    T get();

    /**
     * 设置当前配置值（仅在内存中生效，不会落盘）。
     *
     * <p>注意：这与 NeoForge 的 {@code ModConfigSpec.ConfigValue#set} 语义一致——仅写入内存缓存，
     * 需要持久化时必须显式调用 {@link #save()}。
     *
     * @param value 新值
     */
    void set(T value);

    /**
     * 将当前内存中的值写回磁盘配置文件。
     */
    void save();

    /**
     * @return 该配置项的默认值
     */
    T getDefault();

    default boolean getBoolean() {
        return (Boolean) this.get();
    }

    default int getInt() {
        return (Number) this.get() instanceof Integer value ? value : ((Number) this.get()).intValue();
    }

    default double getDouble() {
        return ((Number) this.get()).doubleValue();
    }

    @SuppressWarnings("unchecked")
    default List<? extends String> getStringList() {
        return (List<? extends String>) this.get();
    }
}
