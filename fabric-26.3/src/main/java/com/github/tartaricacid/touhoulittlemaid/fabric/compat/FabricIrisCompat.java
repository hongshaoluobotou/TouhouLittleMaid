package com.github.tartaricacid.touhoulittlemaid.fabric.compat;

import com.github.tartaricacid.touhoulittlemaid.compat.iris.IrisCompat;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

/**
 * Fabric 端的 Iris 光影兼容实现（与 NeoForge 端 {@code NeoForgeIrisCompat} 对称）。
 *
 * <p>26.3 起 Oculus 已停更，NeoForge/Fabric 两端的光影统一走 Iris，modid 为 {@code iris}。
 */
public final class FabricIrisCompat {
    private static final String IRIS = "iris";

    private FabricIrisCompat() {
    }

    /**
     * 注册阴影通道判断，需要在调用 {@link IrisCompat#init()} 之前执行。
     */
    public static void register() {
        // 未安装 Iris 时直接返回，避免解析 IrisApi 类型。
        if (!Platform.get().isModLoaded(IRIS)) {
            return;
        }
        IrisCompat.setShadowPassCheck(IrisHolder::isRenderingShadowPass);
    }

    /**
     * 单独持有 IrisApi 引用，保证 Iris 缺失时不会触达该类。
     */
    private static final class IrisHolder {
        private static boolean isRenderingShadowPass() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isRenderingShadowPass();
        }
    }
}
