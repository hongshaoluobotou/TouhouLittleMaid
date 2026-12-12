package com.github.tartaricacid.touhoulittlemaid.fabric.compat.top;

import com.github.tartaricacid.touhoulittlemaid.compat.top.TopProviders;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.TheOneProbePlugin;

/**
 * Fabric 端的 TOP 注册入口：通过 {@code theoneprobe} entrypoint 回调。
 *
 * <p>TOP 未安装时 Fabric Loader 不会解析该 entrypoint，本类不会被加载，因此零类加载风险。
 */
public final class FabricTopPlugin implements TheOneProbePlugin {
    @Override
    public void register(ITheOneProbe probe) {
        TopProviders.registerAll(probe);
    }
}
