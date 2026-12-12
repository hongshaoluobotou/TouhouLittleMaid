package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistryHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge 端的注册辅助实现。
 *
 * <p>所有注册先收集到按注册表分组的 {@link DeferredRegister} 中，入口点在模组构造期调用
 * {@link #registerAll(IEventBus)} 统一提交到模组总线。
 */
public final class NeoForgeRegistryHelper implements IRegistryHelper {
    private final Map<Registry<?>, DeferredRegister<?>> registers = new LinkedHashMap<>();

    @Override
    public <T> RegistryObject<T> register(Registry<T> registry, String name, Supplier<T> factory) {
        return register(registry, name, id -> factory.get());
    }

    @Override
    public <T> RegistryObject<T> register(Registry<T> registry, String name, Function<Identifier, T> factory) {
        DeferredRegister<T> deferred = getOrCreate(registry);
        Identifier id = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, name);
        ResourceKey<T> key = ResourceKey.create(registry.key(), id);
        DeferredHolder<T, ? extends T> holder = deferred.register(name, factory);
        return new NeoForgeRegistryObject<>(holder, key);
    }

    @SuppressWarnings("unchecked")
    private <T> DeferredRegister<T> getOrCreate(Registry<T> registry) {
        return (DeferredRegister<T>) this.registers.computeIfAbsent(registry,
                ignored -> DeferredRegister.create(registry, ModInfo.MOD_ID));
    }

    /**
     * 将收集到的所有 {@link DeferredRegister} 注册到模组事件总线。仅应在 NeoForge 入口点调用一次。
     */
    public void registerAll(IEventBus modEventBus) {
        this.registers.values().forEach(deferred -> deferred.register(modEventBus));
    }
}
