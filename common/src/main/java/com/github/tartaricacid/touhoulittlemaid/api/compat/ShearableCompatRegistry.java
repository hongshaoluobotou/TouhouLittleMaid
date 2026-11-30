package com.github.tartaricacid.touhoulittlemaid.api.compat;

/**
 * {@link IShearableCompat} 的注册表。
 */
public final class ShearableCompatRegistry {
    private static volatile IShearableCompat compat = IShearableCompat.empty();

    private ShearableCompatRegistry() {
    }

    public static void set(IShearableCompat shearableCompat) {
        compat = shearableCompat;
    }

    public static IShearableCompat get() {
        return compat;
    }
}
