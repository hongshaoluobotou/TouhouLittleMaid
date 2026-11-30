package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.AquacultureCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.common.GunCommonUtil;
import com.github.tartaricacid.touhoulittlemaid.compat.kaleidoscope.KaleidoscopeCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.fishing.FishingTypeManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.crop.SpecialCropManager;

/**
 * NeoForge 端的软依赖模组注册。
 *
 * <p>这些注册项需要在公共管理器初始化之前挂载，因此由模组构造阶段调用。
 */
public final class NeoForgeCompatRegistrations {
    private NeoForgeCompatRegistrations() {
    }

    /**
     * 注册任务、作物与钓鱼类型的兼容项
     */
    public static void register() {
        TaskManager.addExtraTaskRegistrar(GunCommonUtil::initAndAddTask);
        SpecialCropManager.addExtraHandlerRegistrar(KaleidoscopeCompat::addCropHandlers);
        FishingTypeManager.addExtraTypeRegistrar(AquacultureCompat::registerFishingType);
    }
}
