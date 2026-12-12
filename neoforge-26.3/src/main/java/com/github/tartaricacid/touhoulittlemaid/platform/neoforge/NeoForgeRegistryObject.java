package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * NeoForge 端的 {@link RegistryObject} 实现，包装 {@link DeferredHolder}。
 */
public final class NeoForgeRegistryObject<T> implements RegistryObject<T> {
    private final DeferredHolder<T, ? extends T> holder;
    private final ResourceKey<T> key;

    public NeoForgeRegistryObject(DeferredHolder<T, ? extends T> holder, ResourceKey<T> key) {
        this.holder = holder;
        this.key = key;
    }

    @Override
    public Identifier getId() {
        return this.key.identifier();
    }

    @Override
    public ResourceKey<T> getKey() {
        return this.key;
    }

    @Override
    public T get() {
        return this.holder.get();
    }

    @Override
    public String toString() {
        return "NeoForgeRegistryObject{" + this.key + "}";
    }
}
