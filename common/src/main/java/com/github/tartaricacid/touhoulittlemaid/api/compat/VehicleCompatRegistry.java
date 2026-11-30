package com.github.tartaricacid.touhoulittlemaid.api.compat;

/**
 * {@link IVehicleCompat} 的注册表。
 */
public final class VehicleCompatRegistry {
    private static volatile IVehicleCompat compat = IVehicleCompat.empty();

    private VehicleCompatRegistry() {
    }

    public static void set(IVehicleCompat vehicleCompat) {
        compat = vehicleCompat;
    }

    public static IVehicleCompat get() {
        return compat;
    }
}
