package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

/**
 * 注册入口的通用辅助方法。
 */
public final class InitHelper {
    private InitHelper() {
    }

    /**
     * 生成带模组命名空间的 ID
     */
    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, name);
    }

    /**
     * 注册对象，工厂方法接收完整 ID
     */
    public static <T> RegistryObject<T> register(Registry<T> registry, String name, Function<Identifier, T> factory) {
        return Platform.get().getRegistryHelper().register(registry, name, factory);
    }

    /**
     * 注册对象
     */
    public static <T> RegistryObject<T> register(Registry<T> registry, String name, java.util.function.Supplier<T> factory) {
        return Platform.get().getRegistryHelper().register(registry, name, factory);
    }

    /**
     * 泛型转换辅助，用于注册返回值类型推断
     */
    @SuppressWarnings("unchecked")
    public static <T> T cast(Object object) {
        return (T) object;
    }

    /**
     * 快捷注册物品，并自动设置物品 ID
     */
    public static RegistryObject<net.minecraft.world.item.Item> registerItem(String name,
                                                                            Function<Identifier, net.minecraft.world.item.Item> factory) {
        return register(BuiltInRegistries.ITEM, name, factory);
    }
}
