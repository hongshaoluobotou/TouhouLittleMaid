package com.github.tartaricacid.touhoulittlemaid.platform.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 跨加载器的注册辅助接口。
 *
 * <p>公共代码通过 {@code Platform.get().getRegistryHelper()} 取得实现。
 * NeoForge 端收集到 {@code DeferredRegister} 中，由入口点在模组总线上统一注册；
 * Fabric 端在调用时立即注册。
 */
public interface IRegistryHelper {
    /**
     * 注册一个对象。工厂方法不接收 ID，适用于无需在构造期设置 ID 的类型。
     */
    <T> RegistryObject<T> register(Registry<T> registry, String name, Supplier<T> factory);

    /**
     * 注册一个对象。工厂方法接收完整 ID，适用于需要在构造期设置 ID 的类型（如 Item、Block）。
     */
    <T> RegistryObject<T> register(Registry<T> registry, String name, Function<Identifier, T> factory);
}
