package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.input.MaidClientKeyHandler;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.world.MaidAreaRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.world.WorldRenderStage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * NeoForge 客户端事件到公共逻辑的桥接。
 *
 * <p>渲染、世界标记、按键、提示文本等逻辑都放在 common，这里只负责事件接线。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEventBridge {
    private NeoForgeClientEventBridge() {
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        MaidClientKeyHandler.onKey(event.getAction(), event.getKeyEvent());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        AddInformationEvent.appendTooltips(event.getItemStack(), event.getToolTip());
    }

    @SubscribeEvent
    public static void onPlayerJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            PlayerLoggedInNotice.onPlayerJoin(player);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStageAfterBlocks(RenderLevelStageEvent.AfterOpaqueBlocks event) {
        CompassRenderEvent.render(WorldRenderStage.AFTER_OPAQUE_BLOCKS);
        WirelessIORenderEvent.render(WorldRenderStage.AFTER_OPAQUE_BLOCKS);
    }

    @SubscribeEvent
    public static void onRenderLevelStageAfterFeatures(RenderLevelStageEvent.AfterOpaqueFeatures event) {
        MaidAreaRenderEvent.render(WorldRenderStage.AFTER_OPAQUE_FEATURES);
    }

    @SubscribeEvent
    public static void onRenderLevelStageAfterParticles(RenderLevelStageEvent.AfterTranslucentParticles event) {
        ScrollRenderEvent.render(WorldRenderStage.AFTER_TRANSLUCENT_PARTICLES);
    }
}
