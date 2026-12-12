package com.github.tartaricacid.touhoulittlemaid.fabric.client;

//#if MC<260400
import com.github.tartaricacid.touhoulittlemaid.client.model.DebugFloorModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.blockentity.*;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.*;
import com.github.tartaricacid.touhoulittlemaid.entity.item.*;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityDanmaku;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityThrowPowerPoint;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.MaidFishingHook;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import com.github.tartaricacid.touhoulittlemaid.client.model.DebugFloorModel;
//#endif

/**
 * Fabric 端的实体与方块实体渲染器注册。
 */
public final class FabricEntityRenderers {
    private FabricEntityRenderers() {
    }

    /**
     * 注册渲染器与模型层
     */
    public static void register() {
//#if MC<260400
        EntityRendererRegistry.register(EntityMaid.TYPE, EntityMaidRenderer::new);
        EntityRendererRegistry.register(EntityChair.TYPE, EntityChairRenderer::new);
        EntityRendererRegistry.register(EntityFairy.TYPE, EntityFairyRenderer::new);
        EntityRendererRegistry.register(EntityDanmaku.TYPE, EntityDanmakuRenderer::new);
        EntityRendererRegistry.register(EntityPowerPoint.TYPE, EntityPowerPointRenderer::new);
        EntityRendererRegistry.register(EntityExtinguishingAgent.TYPE, EntityExtinguishingAgentRenderer::new);
        EntityRendererRegistry.register(EntityBox.TYPE, EntityBoxRender::new);
        EntityRendererRegistry.register(EntityThrowPowerPoint.TYPE, ThrownItemRenderer::new);
        EntityRendererRegistry.register(EntityTombstone.TYPE, EntityTombstoneRenderer::new);
        EntityRendererRegistry.register(EntitySit.TYPE, EntitySitRenderer::new);
        EntityRendererRegistry.register(EntityBroom.TYPE, EntityBroomRender::new);
        EntityRendererRegistry.register(MaidFishingHook.TYPE, MaidFishingHookRenderer::new);

        BlockEntityRendererRegistry.register(InitBlocks.ALTAR_BE.get(), AltarRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.STATUE_BE.get(), StatueRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.GARAGE_KIT_BE.get(), GarageKitRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.GOMOKU_BE.get(), GomokuRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.CCHESS_BE.get(), CChessRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.WCHESS_BE.get(), WChessRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.KEYBOARD_BE.get(), KeyboardRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.BOOKSHELF_BE.get(), BookshelfRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.COMPUTER_BE.get(), ComputerRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.SHRINE_BE.get(), ShrineRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.PICNIC_MAT_BE.get(), PicnicMatRender::new);
        BlockEntityRendererRegistry.register(InitBlocks.MAID_BED_BE.get(), MaidBedRenderer::new);
        BlockEntityRendererRegistry.register(InitBlocks.SNACK_CABINET_BE.get(), SnackCabinetRenderer::new);
//#else
        ClientRegistrations.entities();
        ClientRegistrations.blockEntities();
        ClientRegistrations.specialModels();
//#endif

        ModelLayerRegistry.registerModelLayer(DebugFloorModel.LAYER, DebugFloorModel::createBodyLayer);
    }
}
