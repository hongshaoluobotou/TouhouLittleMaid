package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.api.compat.VehicleCompatRegistry;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.swarfare.SWarfareCompat;
import net.minecraft.world.entity.Entity;

/**
 * NeoForge 端注册的软依赖载具判断实现。
 */
public final class NeoForgeVehicleCompat {
    private NeoForgeVehicleCompat() {
    }

    /**
     * 注册兼容模组的载具判断
     */
    public static void register() {
        VehicleCompatRegistry.set(entity -> entity instanceof Entity e && SWarfareCompat.isVehicle(e));
    }
}
