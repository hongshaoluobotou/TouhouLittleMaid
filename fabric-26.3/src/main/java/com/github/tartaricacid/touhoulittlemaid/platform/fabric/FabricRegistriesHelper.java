package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.registry.BuiltInRegistriesHelper;
import com.mojang.brigadier.arguments.ArgumentType;
//#if MC<260400
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
//#endif
import net.minecraft.resources.Identifier;

/**
 * Fabric 端的注册表引用实现。
 */
public final class FabricRegistriesHelper extends BuiltInRegistriesHelper {
    //#if MC<260400
    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>>
    void registerCommandArgumentType(Identifier id, Class<? extends A> argumentClass, ArgumentTypeInfo<A, T> info) {
        // Fabric API 会同时写入注册表与 ArgumentTypeInfos 的类映射
        ArgumentTypeRegistry.registerArgumentType(id, argumentClass, info);
    }
    //#endif
}
