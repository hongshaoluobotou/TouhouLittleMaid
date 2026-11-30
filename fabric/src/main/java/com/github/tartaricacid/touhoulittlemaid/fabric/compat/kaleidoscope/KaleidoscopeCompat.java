package com.github.tartaricacid.touhoulittlemaid.fabric.compat.kaleidoscope;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry;
import com.github.tartaricacid.touhoulittlemaid.entity.task.crop.SpecialCropManager;
import com.github.tartaricacid.touhoulittlemaid.fabric.compat.kaleidoscope.crop.RiceCropHandler;
import com.github.tartaricacid.touhoulittlemaid.fabric.compat.kaleidoscope.edible.BlockFoodEdible;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

/**
 * Kaleidoscope Cookery 兼容（Fabric 端）。
 *
 * <p>26.3 只有第三方 Fabric 移植（{@code kaleidoscope-cookery-refabricated}，modid 仍为
 * {@code kaleidoscope_cookery}），NeoForge 端无 26.3 上游，因此本兼容只在 Fabric 生效。
 */
public final class KaleidoscopeCompat {
    public static final String COOKERY_ID = "kaleidoscope_cookery";

    private KaleidoscopeCompat() {
    }

    public static void addCropHandlers(SpecialCropManager manager) {
        if (Platform.get().isModLoaded(COOKERY_ID)) {
            RiceCropHandler.addCropHandlers(manager);
        }
    }

    public static void addBlockFoods(EdibleBlockRegistry manager) {
        if (Platform.get().isModLoaded(COOKERY_ID)) {
            manager.add(new BlockFoodEdible());
        }
    }
}
