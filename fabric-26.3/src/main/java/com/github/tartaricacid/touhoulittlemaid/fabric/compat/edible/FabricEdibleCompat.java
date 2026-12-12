package com.github.tartaricacid.touhoulittlemaid.fabric.compat.edible;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

public final class FabricEdibleCompat {
    private FabricEdibleCompat() {}
    public static void register(EdibleBlockRegistry registry) {
        if (Platform.get().isModLoaded(FarmersDelightCompat.ID)) {
            FarmersDelightCompat.addFarmersDelightEdible(registry);
        }
        com.github.tartaricacid.touhoulittlemaid.fabric.compat.kaleidoscope.KaleidoscopeCompat.addBlockFoods(registry);
    }
}
