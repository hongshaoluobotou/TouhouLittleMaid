package com.github.tartaricacid.touhoulittlemaid.compat.iris;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import java.util.function.BooleanSupplier;

/**
 * Iris 光影兼容。
 *
 * <p>Iris 只提供 NeoForge 侧的 API，因此公共代码不直接引用它：
 * NeoForge 客户端把 {@link #setShadowPassCheck(BooleanSupplier)} 注册为真实实现，
 * 其它环境保持 {@code false}。
 */
public class IrisCompat {
    private static final String MOD_ID = "iris";
    private static boolean INSTALLED = false;
    private static BooleanSupplier shadowPassCheck = () -> false;

    public static void init() {
        if (Platform.get().isModLoaded(MOD_ID)) {
            try {
                shadowPassCheck.getAsBoolean();
                INSTALLED = true;
            } catch (Throwable e) {
                INSTALLED = false;
            }
        }
    }

    /**
     * 由 NeoForge 客户端注册真实的阴影通道判断
     */
    public static void setShadowPassCheck(BooleanSupplier check) {
        shadowPassCheck = check;
    }

    public static boolean isInstalled() {
        return INSTALLED;
    }

    public static boolean isRenderingShadow() {
        return INSTALLED && shadowPassCheck.getAsBoolean();
    }
}
