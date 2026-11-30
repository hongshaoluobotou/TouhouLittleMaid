package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.compat.iris.IrisCompat;
import net.irisshaders.iris.api.v0.IrisApi;

/**
 * NeoForge 端的 Iris 光影兼容实现（Fabric 侧由其它模组提供，暂不接入）。
 */
public final class NeoForgeIrisCompat {
    private NeoForgeIrisCompat() {
    }

    /**
     * 注册阴影通道判断，需要在调用 {@link IrisCompat#init()} 之前执行
     */
    public static void register() {
        IrisCompat.setShadowPassCheck(() -> IrisApi.getInstance().isRenderingShadowPass());
    }
}
