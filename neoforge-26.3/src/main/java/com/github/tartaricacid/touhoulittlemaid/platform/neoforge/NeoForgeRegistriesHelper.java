package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.registry.BuiltInRegistriesHelper;
//#if MC<260400
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
//#endif
import net.minecraft.resources.Identifier;

/**
 * NeoForge 端的注册表引用实现。
 */
public final class NeoForgeRegistriesHelper extends BuiltInRegistriesHelper {
    private final NeoForgeRegistryHelper registryHelper;

    public NeoForgeRegistriesHelper(NeoForgeRegistryHelper registryHelper) {
        this.registryHelper = registryHelper;
    }

    //#if MC<260400
    @Override
    @SuppressWarnings("unchecked")
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>>
    void registerCommandArgumentType(Identifier id, Class<? extends A> argumentClass, ArgumentTypeInfo<A, T> info) {
        // NeoForge 内置注册表已冻结，必须通过 DeferredRegister 延迟注册；
        // 同时在该时机填充 ArgumentTypeInfos 的“参数类型类 -> info”映射
        this.registryHelper.register(commandArgumentTypes(), id.getPath(),
                ignored -> ArgumentTypeInfos.registerByClass((Class<A>) argumentClass, info));
    }
    //#endif
}
