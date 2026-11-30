package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.client.event.AddInformationEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.CompassRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.world.MaidAreaRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.PlayerLoggedInNotice;
import com.github.tartaricacid.touhoulittlemaid.client.event.ScrollRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.ShowOptifineScreen;
import com.github.tartaricacid.touhoulittlemaid.client.event.WirelessIORenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.input.MaidClientKeyHandler;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.world.WorldRenderStage;
import com.github.tartaricacid.touhoulittlemaid.client.util.EntityCacheUtil;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;

/**
 * Fabric 端的客户端事件接桥。
 */
public final class FabricClientEvents {
    private static final Identifier LOW_PHASE = Identifier.fromNamespaceAndPath("touhou_little_maid", "low");

    private FabricClientEvents() {
    }

    /**
     * 注册全部客户端事件
     */
    public static void register() {
        // 物品提示：饰品、背包说明
        ItemTooltipCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, LOW_PHASE);
        ItemTooltipCallback.EVENT.register(LOW_PHASE,
                (stack, context, flag, tooltips) -> AddInformationEvent.appendTooltips(stack, tooltips));

        // 世界渲染
        LevelRenderEvents.AFTER_OPAQUE_TERRAIN.register(context -> {
            CompassRenderEvent.render(WorldRenderStage.AFTER_OPAQUE_BLOCKS);
            WirelessIORenderEvent.render(WorldRenderStage.AFTER_OPAQUE_BLOCKS);
        });
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(context ->
                MaidAreaRenderEvent.render(WorldRenderStage.AFTER_OPAQUE_FEATURES));
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(context ->
                ScrollRenderEvent.render(WorldRenderStage.AFTER_TRANSLUCENT_PARTICLES));

        // 进入世界：首次提示、清空实体缓存
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                PlayerLoggedInNotice.onPlayerJoin(client.player);
            }
        });
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> EntityCacheUtil.onChangeDim(world));

        // 标题界面检查 Optifine
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                ShowOptifineScreen.onTitleScreen(screen);
            }
        });

        // 命名牌交互
        com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().registerEvent(
                com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                MaidClientKeyHandler::onInteractMaid);

        // 实体 ID 复制物品：右键实体时把注册名复制到剪贴板
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() && player.getItemInHand(hand).is(
                    com.github.tartaricacid.touhoulittlemaid.init.InitItems.ENTITY_ID_COPY.get())) {
                Identifier key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
                if (key != null) {
                    net.minecraft.client.Minecraft.getInstance().keyboardHandler.setClipboard(key.toString());
                    player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                            "message.touhou_little_maid.entity_id_copy.copy", key.toString()));
                }
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
    }
}
