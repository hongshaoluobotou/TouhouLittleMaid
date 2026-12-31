package com.github.tartaricacid.touhoulittlemaid.platform.network;

import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.client.chatbubble.ClientChatBubbles;
import com.github.tartaricacid.touhoulittlemaid.network.client.*;
import com.github.tartaricacid.touhoulittlemaid.network.client.ai.SyncAISitesPacketProxy;
import com.github.tartaricacid.touhoulittlemaid.network.client.ai.SyncMaidAIDataPacketProxy;
import com.github.tartaricacid.touhoulittlemaid.network.client.ai.TTSAudioToClientPackageProxy;
import com.github.tartaricacid.touhoulittlemaid.network.client.ai.TTSSystemAudioToClientPackageProxy;
import com.github.tartaricacid.touhoulittlemaid.network.message.*;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncAISitesPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncMaidAIDataPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSAudioToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSSystemAudioToClientPackage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端数据包处理器注册表。
 *
 * <p>把原本直接依赖客户端 GUI/音效类的代理类（{@code xxxProxy}）从公共数据包中解耦：
 * 公共包的 {@code handle} 只按载荷类查找处理器，实际实现在各加载器的客户端侧注册。
 */
public final class ClientPacketHandlers {
    private static final Map<Class<?>, Handler<?>> HANDLERS = new ConcurrentHashMap<>();

    private ClientPacketHandlers() {
    }

    /**
     * 注册全部客户端代理处理器。双端共用同一份清单（顺序即注册顺序，不可随意调整），
     * 各加载器的客户端入口（仅客户端调用）只需调此方法即可，避免两端重复样板。
     */
    public static void registerDefaultHandlers() {
        register(OpenChairGuiPackage.class, OpenChairGuiPackageProxy::handle);
        register(OpenSwitcherGuiPackage.class, OpenSwitcherGuiPackageProxy::handle);
        register(OpenBeaconGuiPackage.class, OpenBeaconGuiPackageProxy::handle);
        register(OpenPlayerInventoryPackage.class, OpenPlayerInventoryPackageProxy::handle);
        register(CheckSchedulePosPacket.class, CheckSchedulePosPacketProxy::handle);
        register(CuriosS2CUpdatePacket.class, CuriosS2CUpdatePacketProxy::handle);

        register(SyncDataPackage.class, SyncDataPackageProxy::handle);
        register(SyncBaublePackage.class, SyncBaublePackageProxy::handle);
        register(SyncMaidAreaPackage.class, SyncMaidAreaPackageProxy::handle);
        register(MaidAnimationPackage.class, MaidAnimationPackageProxy::handle);
        register(FoxScrollPackage.class, FoxScrollPackageProxy::handle);

        register(CarryOnTutorialPacket.class, request -> NetworkHandler.sendToServer(
                new CarryOnTutorialPacket(request.requestId(), MaidConfig.GLOBAL_MAID_SHOW_CHAT_BUBBLE.get())));
        register(MaidChatBubblePacket.class, ClientChatBubbles::receive);
        register(ItemBreakPackage.class, ItemBreakPackageProxy::handle);
        register(SendEffectPackage.class, SendEffectPackageProxy::handle);
        register(SpawnParticlePackage.class, SpawnParticlePackageProxy::handle);
        register(TeleportItemParticlePackage.class, TeleportItemParticlePackageProxy::handle);
        register(BeaconAbsorbPackage.class, BeaconAbsorbPackageProxy::handle);

        register(PlayMaidSoundPackage.class, PlayMaidSoundPackageProxy::handle);
        register(PlayMaidSoundAtPosPackage.class, PlayMaidSoundAtPosPackageProxy::handle);

        register(CChessToClientPackage.class, CChessToClientPackageProxy::handle);
        register(WChessToClientPackage.class, WChessToClientPackageProxy::handle);
        register(GomokuClientPackage.class, GomokuClientPackageProxy::handle);

        register(SyncAISitesPacket.class, SyncAISitesPacketProxy::handle);
        register(SyncMaidAIDataPacket.class, SyncMaidAIDataPacketProxy::handle);
        register(TTSAudioToClientPackage.class, TTSAudioToClientPackageProxy::handle);
        register(TTSSystemAudioToClientPackage.class, TTSSystemAudioToClientPackageProxy::handle);

        register(SyncYsmMaidDataPackage.class, SyncYsmMaidDataPackageProxy::handle);
    }

    /**
     * 注册处理器
     *
     * @param payloadClass 载荷类型
     * @param handler      处理器
     */
    public static <P> void register(Class<P> payloadClass, Handler<P> handler) {
        HANDLERS.put(payloadClass, handler);
    }

    /**
     * 执行处理器；未注册时静默忽略
     */
    @SuppressWarnings("unchecked")
    public static <P> void handle(P payload) {
        Handler<P> handler = (Handler<P>) HANDLERS.get(payload.getClass());
        if (handler != null) {
            handler.handle(payload);
        }
    }

    /**
     * 判断是否已注册
     */
    public static boolean isRegistered(Class<?> payloadClass) {
        return HANDLERS.containsKey(payloadClass);
    }

    /**
     * 客户端处理器
     */
    @FunctionalInterface
    public interface Handler<P> {
        void handle(P payload);
    }
}
