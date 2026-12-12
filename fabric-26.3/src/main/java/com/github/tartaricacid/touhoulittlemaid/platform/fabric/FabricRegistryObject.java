package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Fabric 端的 {@link RegistryObject} 实现。对象在注册时立即绑定。
 */
public final class FabricRegistryObject<T> implements RegistryObject<T> {
    private final Registry<T> registry;
    private final Identifier id;
    private final T value;

    public FabricRegistryObject(Registry<T> registry, Identifier id, T value) {
        this.registry = registry;
        this.id = id;
        this.value = value;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public ResourceKey<T> getKey() {
        return ResourceKey.create(this.registry.key(), this.id);
    }

    @Override
    public T get() {
        return this.value;
    }

    @Override
    public String toString() {
        return "FabricRegistryObject{" + this.id + "}";
    }
}
