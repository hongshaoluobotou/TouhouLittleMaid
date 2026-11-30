package com.github.tartaricacid.touhoulittlemaid.platform.config;

import java.util.List;

/**
 * 配置值注册表的抽象。
 *
 * <p>公共配置类只依赖这里定义的方法，各加载器提供具体实现（NeoForge 使用 {@code ModConfigSpec}，
 * Fabric 使用自带的 JSON 配置实现）。
 */
public interface IConfigBuilder {
    /**
     * 设置当前条目的翻译键
     */
    IConfigBuilder translation(String translationKey);

    /**
     * 设置当前条目的注释（可多次调用，追加多行）
     */
    IConfigBuilder comment(String... comment);

    /**
     * 进入一个分类
     */
    IConfigBuilder push(String path);

    /**
     * 退出当前分类
     */
    IConfigBuilder pop();

    IConfigValue<Boolean> define(String path, boolean defaultValue);

    IConfigValue<Integer> defineInRange(String path, int defaultValue, int min, int max);

    IConfigValue<Double> defineInRange(String path, double defaultValue, double min, double max);

    IConfigValue<String> define(String path, String defaultValue);

    IConfigValue<List<? extends String>> defineList(String path, List<String> defaultValue);

    /**
     * 定义枚举值
     */
    <E extends Enum<E>> IConfigValue<E> defineEnum(String path, E defaultValue);
}
