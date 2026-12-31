package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarriedChatBubbles;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.util.OwnerUuidRemapper;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/**
 * Fabric 端服务端事件注册。
 *
 * <p>用于补充 NeoForge 通过 {@code PlayerEvent.PlayerLoggedInEvent} 处理的逻辑（见 {@code EnterServerEvent}）：
 * 进服时触发首次进服奖励的进度触发器（奖励由 {@code advancement/give_smart_slab.json} 的 loot 表发放），
 * 并调用 {@link OwnerUuidRemapper} 修复离线单人改昵称后的 owner UUID 失配。
 */
public final class FabricServerEvents {
    private FabricServerEvents() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register(FabricServerEvents::onPlayerJoin);
    }

    private static void onPlayerJoin(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server) {
        ServerPlayer player = handler.getPlayer();
        // 必须先处理改名重映射：它会把旧身份已完成的一次性奖励进度迁移到新 UUID，
        // 之后首次进服奖励触发器才会是空操作，避免每次改名都重复发放魂符。
        OwnerUuidRemapper.remapOnLogin(server, player);
        // 首次进服奖励：进度只在第一次满足时完成，之后重复登录不会重复发放
        InitTrigger.GIVE_SMART_SLAB_CONFIG.get().trigger(player);
        InitTrigger.GIVE_PATCHOULI_BOOK_CONFIG.get().trigger(player);
        CarriedChatBubbles.onLogin(player);
    }
}
