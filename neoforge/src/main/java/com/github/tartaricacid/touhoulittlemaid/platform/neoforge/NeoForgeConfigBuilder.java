package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * NeoForge 端的配置构建器，直接包装 {@link ModConfigSpec.Builder}。
 */
public final class NeoForgeConfigBuilder implements IConfigBuilder {
    private final ModConfigSpec.Builder builder;

    public NeoForgeConfigBuilder(ModConfigSpec.Builder builder) {
        this.builder = builder;
    }

    @Override
    public IConfigBuilder translation(String translationKey) {
        this.builder.translation(translationKey);
        return this;
    }

    @Override
    public IConfigBuilder comment(String... comment) {
        this.builder.comment(comment);
        return this;
    }

    @Override
    public IConfigBuilder push(String path) {
        this.builder.push(path);
        return this;
    }

    @Override
    public IConfigBuilder pop() {
        this.builder.pop();
        return this;
    }

    @Override
    public IConfigValue<Boolean> define(String path, boolean defaultValue) {
        return new NeoForgeConfigValue<>(this.builder.define(path, defaultValue));
    }

    @Override
    public IConfigValue<Integer> defineInRange(String path, int defaultValue, int min, int max) {
        return new NeoForgeConfigValue<>(this.builder.defineInRange(path, defaultValue, min, max));
    }

    @Override
    public IConfigValue<Double> defineInRange(String path, double defaultValue, double min, double max) {
        return new NeoForgeConfigValue<>(this.builder.defineInRange(path, defaultValue, min, max));
    }

    @Override
    public IConfigValue<String> define(String path, String defaultValue) {
        return new NeoForgeConfigValue<>(this.builder.define(path, defaultValue));
    }

    @Override
    public IConfigValue<List<? extends String>> defineList(String path, List<String> defaultValue) {
        return new NeoForgeConfigValue<>(this.builder.defineList(path, defaultValue, NeoForgeConfigBuilder::isString));
    }

    @Override
    public <E extends Enum<E>> IConfigValue<E> defineEnum(String path, E defaultValue) {
        return new NeoForgeConfigValue<>(this.builder.defineEnum(path, defaultValue));
    }

    private static boolean isString(Object obj) {
        return obj instanceof String;
    }

    /**
     * @return 底层构建器
     */
    public ModConfigSpec.Builder unwrap() {
        return this.builder;
    }

    private record NeoForgeConfigValue<T>(ModConfigSpec.ConfigValue<T> delegate) implements IConfigValue<T> {
        @Override
        public T get() {
            return this.delegate.get();
        }

        @Override
        public void set(T value) {
            this.delegate.set(value);
        }

        @Override
        public void save() {
            this.delegate.save();
        }

        @Override
        public T getDefault() {
            return this.delegate.getDefault();
        }
    }
}
