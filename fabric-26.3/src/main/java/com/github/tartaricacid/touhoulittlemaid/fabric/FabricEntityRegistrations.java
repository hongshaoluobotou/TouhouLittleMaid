package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Fabric 端的实体相关初始化：默认属性与生成位置。
 */
public final class FabricEntityRegistrations {
    private FabricEntityRegistrations() {
    }

    /**
     * 注册实体的默认属性与生成位置
     */
    public static void register() {
        FabricDefaultAttributeRegistry.register(InitEntities.MAID.get(), InitAttribute.createMaidAttributes());
        FabricDefaultAttributeRegistry.register(InitEntities.FAIRY.get(), InitAttribute.createFairyAttributes());
        FabricDefaultAttributeRegistry.register(InitEntities.CHAIR.get(), LivingEntity.createLivingAttributes());
        FabricDefaultAttributeRegistry.register(InitEntities.BROOM.get(), LivingEntity.createLivingAttributes());

        SpawnPlacements.register(
                InitEntities.FAIRY.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                EntityFairy::checkFairySpawnRules
        );
    }
}
