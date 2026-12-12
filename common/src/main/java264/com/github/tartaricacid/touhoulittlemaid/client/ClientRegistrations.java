package com.github.tartaricacid.touhoulittlemaid.client;

import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.backpack.*;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.config.MaidConfigContainerGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.AttackTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.DefaultMaidTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.PicnicBasketContainerScreen;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.WirelessIOContainerGui;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.blockentity.*;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.*;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.item.ChairItemRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.item.GarageKitItemRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.item.*;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityDanmaku;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityThrowPowerPoint;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.MaidFishingHook;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.*;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.config.MaidConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.PicnicBasketContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.WirelessIOContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.AttackTaskConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.DefaultMaidTaskConfigContainer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ClientRegistrations {
    private ClientRegistrations() {
    }

    public static void entities() {
        entity(EntityMaid.TYPE, EntityMaidRenderer::new);
        entity(EntityChair.TYPE, EntityChairRenderer::new);
        entity(EntityFairy.TYPE, EntityFairyRenderer::new);
        entity(EntityDanmaku.TYPE, EntityDanmakuRenderer::new);
        entity(EntityPowerPoint.TYPE, EntityPowerPointRenderer::new);
        entity(EntityExtinguishingAgent.TYPE, EntityExtinguishingAgentRenderer::new);
        entity(EntityBox.TYPE, EntityBoxRender::new);
        entity(EntityThrowPowerPoint.TYPE, ThrownItemRenderer::new);
        entity(EntityTombstone.TYPE, EntityTombstoneRenderer::new);
        entity(EntitySit.TYPE, EntitySitRenderer::new);
        entity(EntityBroom.TYPE, EntityBroomRender::new);
        entity(MaidFishingHook.TYPE, MaidFishingHookRenderer::new);
    }

    public static void blockEntities() {
        blockEntity(InitBlocks.ALTAR_BE.get(), AltarRenderer::new);
        blockEntity(InitBlocks.STATUE_BE.get(), StatueRenderer::new);
        blockEntity(InitBlocks.GARAGE_KIT_BE.get(), GarageKitRenderer::new);
        blockEntity(InitBlocks.GOMOKU_BE.get(), GomokuRenderer::new);
        blockEntity(InitBlocks.CCHESS_BE.get(), CChessRenderer::new);
        blockEntity(InitBlocks.WCHESS_BE.get(), WChessRenderer::new);
        blockEntity(InitBlocks.KEYBOARD_BE.get(), KeyboardRenderer::new);
        blockEntity(InitBlocks.BOOKSHELF_BE.get(), BookshelfRenderer::new);
        blockEntity(InitBlocks.COMPUTER_BE.get(), ComputerRenderer::new);
        blockEntity(InitBlocks.SHRINE_BE.get(), ShrineRenderer::new);
        blockEntity(InitBlocks.PICNIC_MAT_BE.get(), PicnicMatRender::new);
        blockEntity(InitBlocks.MAID_BED_BE.get(), MaidBedRenderer::new);
        blockEntity(InitBlocks.SNACK_CABINET_BE.get(), SnackCabinetRenderer::new);
    }

    public static void screens() {
        screen(EmptyBackpackContainer.TYPE, EmptyBackpackContainerScreen::new);
        screen(SmallBackpackContainer.TYPE, SmallBackpackContainerScreen::new);
        screen(MiddleBackpackContainer.TYPE, MiddleBackpackContainerScreen::new);
        screen(BigBackpackContainer.TYPE, BigBackpackContainerScreen::new);
        screen(BaubleContainer.TYPE, BaubleContainerScreen::new);
        screen(MaidConfigContainer.TYPE, MaidConfigContainerGui::new);
        screen(WirelessIOContainer.TYPE, WirelessIOContainerGui::new);
        screen(PicnicBasketContainer.TYPE, PicnicBasketContainerScreen::new);
        screen(DefaultMaidTaskConfigContainer.TYPE, DefaultMaidTaskConfigGui::new);
        screen(AttackTaskConfigContainer.TYPE, AttackTaskConfigGui::new);
    }

    public static void specialModels() {
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, ChairItemRenderer.CHAIR_ITEM_RENDERER, ChairItemRenderer.Unbaked.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, GarageKitItemRenderer.GARAGE_KIT_ITEM_RENDERER, GarageKitItemRenderer.Unbaked.MAP_CODEC);
    }

    public static <T extends Entity> void entity(EntityType<T> type, EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(
            BlockEntityType<T> type, BlockEntityRendererProvider<T, S> provider) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }

    public static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), constructor);
    }
}
