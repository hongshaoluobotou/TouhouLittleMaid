package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry;
import com.github.tartaricacid.touhoulittlemaid.client.ClientTickCounter;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.AnimationRegister;
import com.github.tartaricacid.touhoulittlemaid.client.animation.special.HardcodedAnimation;
import com.github.tartaricacid.touhoulittlemaid.client.download.InfoGetManager;
import com.github.tartaricacid.touhoulittlemaid.client.resource.bedrock.InternalBedrockModelManager;
import com.github.tartaricacid.touhoulittlemaid.client.resource.listener.CustomPackReloadListener;
import com.github.tartaricacid.touhoulittlemaid.client.resource.listener.EmojiReloadListener;
import com.github.tartaricacid.touhoulittlemaid.client.tooltip.ClientItemContainerTooltip;
import com.github.tartaricacid.touhoulittlemaid.client.tooltip.ClientMaidTooltip;
import com.github.tartaricacid.touhoulittlemaid.compat.immersivemelodies.client.ImmersiveMelodiesCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.iris.IrisCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.patpat.PatPatCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.simplehats.SimpleHatsCompat;
import com.github.tartaricacid.touhoulittlemaid.fabric.compat.FabricIrisCompat;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.ItemContainerTooltip;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.ItemMaidTooltip;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.fabric.FabricAttachmentRegistrations;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;

/**
 * Fabric 客户端入口。
 *
 * <p>负责注册公共代码需要的客户端钩子、资源重载监听器、渲染相关工具提示以及动画状态机。
 */
public final class TouhouLittleMaidFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 公共代码的客户端能力
        ClientHooksRegistry.set(new FabricClientHooks());

        FabricAttachmentRegistrations.register();
        FabricClientEvents.register();
        FabricRecipeSync.register();
        FabricBackpackRenderData.register();
        FabricClientNetworkHandlers.register();
        // 客户端数据包处理器（GUI/音效代理）
        com.github.tartaricacid.touhoulittlemaid.fabric.FabricClientPacketHandlers.register();
        FabricClientKeyBindings.register();
        FabricScreenRegistrations.register();
        FabricEntityRenderers.register();
        FabricHudRegistrations.register();
        registerReloadListeners();
        registerTooltips();
        registerTickCallbacks();

        AnimationRegister.registerAnimationState();
        HardcodedAnimation.register();

        // 客户端兼容（除 Iris 外的实现均为平台无关）
        SimpleHatsCompat.init();
        ImmersiveMelodiesCompat.init();
        PatPatCompat.init();
        // Iris 阴影通道判断必须在 IrisCompat.init() 之前注册（与 NeoForge 端 NeoForgeIrisCompat 对称）。
        FabricIrisCompat.register();
        IrisCompat.init();

        InfoGetManager.onClientSetup();
    }

    private void registerReloadListeners() {
        InternalBedrockModelManager.INSTANCE = InternalBedrockModelManager.create();
        ResourceLoader loader = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        loader.registerReloadListener(IdentifierUtil.modLoc("bedrock_model"),
                InternalBedrockModelManager.INSTANCE.getModelSet());
        loader.registerReloadListener(IdentifierUtil.modLoc("bedrock_entity_model"),
                InternalBedrockModelManager.INSTANCE.getEntityModelSet());
        loader.registerReloadListener(IdentifierUtil.modLoc("custom_pack"), new CustomPackReloadListener());
        loader.registerReloadListener(IdentifierUtil.modLoc("maid_emoji_reload"), new EmojiReloadListener());
    }

    private void registerTooltips() {
        ClientTooltipComponentCallback.EVENT.register(tooltip -> {
            if (tooltip instanceof ItemMaidTooltip maidTooltip) {
                return new ClientMaidTooltip(maidTooltip);
            }
            if (tooltip instanceof ItemContainerTooltip containerTooltip) {
                return new ClientItemContainerTooltip(containerTooltip);
            }
            return null;
        });
    }

    private void registerTickCallbacks() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            ClientTickCounter.tick();
            FabricClientKeyBindings.tick(client);
            com.github.tartaricacid.touhoulittlemaid.client.util.PendingPassengerQueue.processPending();
        });
    }
}
