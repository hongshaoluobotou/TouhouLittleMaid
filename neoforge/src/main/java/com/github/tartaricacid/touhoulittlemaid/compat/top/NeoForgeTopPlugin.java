package com.github.tartaricacid.touhoulittlemaid.compat.top;

import mcjty.theoneprobe.api.ITheOneProbe;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * NeoForge 端的 TOP 注册入口：通过 IMC {@code getTheOneProbe} 回调。
 */
public final class NeoForgeTopPlugin implements Function<ITheOneProbe, Void> {
    @Nullable
    @Override
    public Void apply(@Nullable ITheOneProbe probe) {
        if (probe != null) {
            TopProviders.registerAll(probe);
        }
        return null;
    }
}
