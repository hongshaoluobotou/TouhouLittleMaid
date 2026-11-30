package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.world.entity.ai.village.poi.PoiType;

/**
 * 兴趣点类型注册。
 */
public final class InitPoi {
    public static final RegistryObject<PoiType> MAID_BED =
            InitHelper.register(Platform.get().getRegistries().poiTypes(), "maid_bed",
                    id -> com.github.tartaricacid.touhoulittlemaid.entity.poi.MaidPoiManager.getMaidBed());
    public static final RegistryObject<PoiType> JOY_BLOCK =
            InitHelper.register(Platform.get().getRegistries().poiTypes(), "joy_block",
                    id -> com.github.tartaricacid.touhoulittlemaid.entity.poi.MaidPoiManager.getJoyBlock());
    public static final RegistryObject<PoiType> HOME_MEAL_BLOCK =
            InitHelper.register(Platform.get().getRegistries().poiTypes(), "home_meal",
                    id -> com.github.tartaricacid.touhoulittlemaid.entity.poi.MaidPoiManager.getHomeMeal());
    public static final RegistryObject<PoiType> SCARECROW =
            InitHelper.register(Platform.get().getRegistries().poiTypes(), "scarecrow",
                    id -> com.github.tartaricacid.touhoulittlemaid.entity.poi.MaidPoiManager.getScarecrow());

    private InitPoi() {
    }
}
