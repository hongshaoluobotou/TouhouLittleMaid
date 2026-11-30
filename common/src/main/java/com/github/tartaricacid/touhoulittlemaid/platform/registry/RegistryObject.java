package com.github.tartaricacid.touhoulittlemaid.platform.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * 跨加载器的注册对象引用。
 *
 * <p>NeoForge 端由 {@code DeferredHolder} 实现（延迟绑定），Fabric 端在注册时立即绑定。
 * 使用方只应依赖 {@link Supplier#get()}、{@link #getId()} 与 {@link #getKey()}。
 *
 * @param <T> 注册类型
 */
public interface RegistryObject<T> extends Supplier<T> {
    /**
     * @return 该对象的注册 ID
     */
    Identifier getId();

    /**
     * @return 该对象的注册键
     */
    ResourceKey<T> getKey();

    /**
     * @return 已注册的对象实例
     */
    @Override
    T get();
}
