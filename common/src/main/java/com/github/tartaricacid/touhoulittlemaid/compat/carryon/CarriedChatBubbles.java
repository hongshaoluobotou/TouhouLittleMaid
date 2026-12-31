package com.github.tartaricacid.touhoulittlemaid.compat.carryon;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidChatBubblePacket;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Carry On 只保存实体 NBT。公开气泡属于同步数据，搬运期间按女仆 UUID 临时保留。 */
public final class CarriedChatBubbles {
    private static final Map<MinecraftServer, CarriedChatBubbles> ACTIVE = new WeakHashMap<>();
    private final Map<UUID, ChatBubbleDataCollection> carried = new HashMap<>();

    public static void onPickup(EntityMaid maid) {
        if (!(maid.level() instanceof ServerLevel level) || !Platform.get().isModLoaded(CompatMods.CARRY_ON)) {
            return;
        }
        var server = level.getServer();
        var active = ACTIVE.computeIfAbsent(server, ignored -> new CarriedChatBubbles());
        var id = maid.getUUID();
        var bubbles = maid.getConfigManager().isChatBubbleShow()
                ? maid.getChatBubbleManager().getChatBubbleDataCollection()
                : ChatBubbleDataCollection.getEmptyCollection();
        active.begin(id, bubbles);
        // Fabric 在 remove 返回后才写回搬运数据。等本次交互结束再向搬运者及其追踪者发送。
        server.schedule(server.wrapRunnable(() -> {
            if (active.carried.get(id) == bubbles && !active.publish(server, id)) {
                active.carried.remove(id);
            }
        }));
    }

    public static void onStartTracking(Entity target, ServerPlayer viewer) {
        if (target instanceof ServerPlayer carrier) {
            sendSnapshot(carrier, viewer);
        }
    }

    public static void onLogin(ServerPlayer player) {
        // 搬运者不会追踪自己，重连后需要单独恢复 HUD 的公开气泡。
        sendSnapshot(player, player);
    }

    private static void sendSnapshot(ServerPlayer carrier, ServerPlayer viewer) {
        var active = ACTIVE.get(carrier.level().getServer());
        if (active == null || active.carried.isEmpty()) {
            return;
        }
        var id = CarryOnDataAccess.carriedEntityId(carrier);
        if (id != null && active.carried.containsKey(id)) {
            NetworkHandler.sendToClientPlayer(active.snapshot(id), viewer);
        }
    }

    public static void onChange(EntityMaid maid) {
        if (!(maid.level() instanceof ServerLevel level) || !Platform.get().isModLoaded(CompatMods.CARRY_ON)
                || !maid.getConfigManager().isChatBubbleShow()) {
            return;
        }
        var server = level.getServer();
        var id = maid.getUUID();
        var bubbles = maid.getChatBubbleManager().getChatBubbleDataCollection();
        var active = ACTIVE.get(server);
        if (active != null && active.carried.get(id) == bubbles) {
            active.publish(server, id);
            return;
        }
        // AI 回调持有旧实体。跨维度放下后，仅刷新接管同一份气泡数据的新实体。
        for (var current : server.getAllLevels()) {
            if (current.getEntity(id) instanceof EntityMaid placed && placed != maid
                    && placed.getChatBubbleManager().getChatBubbleDataCollection() == bubbles) {
                placed.getChatBubbleManager().forceUpdateChatBubble();
                return;
            }
        }
    }

    void begin(UUID id, ChatBubbleDataCollection bubbles) {
        carried.put(id, bubbles);
    }

    ChatBubbleDataCollection take(UUID id) {
        var bubbles = carried.remove(id);
        if (bubbles != null) {
            bubbles.update();
        }
        return bubbles;
    }

    private boolean publish(MinecraftServer server, UUID id) {
        return publish(id, server.getPlayerList().getPlayers(), CarryOnDataAccess::carriedEntityId, NetworkHandler::sendToNearby);
    }

    <P> boolean publish(UUID id, Iterable<P> players, Function<P, UUID> carriedId,
                        BiConsumer<P, MaidChatBubblePacket> sendToTrackingAndSelf) {
        for (var player : players) {
            if (id.equals(carriedId.apply(player))) {
                sendToTrackingAndSelf.accept(player, snapshot(id));
                return true;
            }
        }
        return false;
    }

    MaidChatBubblePacket snapshot(UUID id) {
        // 空快照也必须发送，覆盖上次搬运尚未过期的公开气泡。
        return new MaidChatBubblePacket(id, true, carried.get(id).remainingAt(System.currentTimeMillis()));
    }

    public static void restore(EntityMaid maid) {
        if (!(maid.level() instanceof ServerLevel level)) {
            return;
        }
        var active = ACTIVE.get(level.getServer());
        var bubbles = active == null ? null : active.take(maid.getUUID());
        if (bubbles != null) {
            maid.getEntityData().set(EntityMaid.getChatBubbleKey(), bubbles, true);
        }
    }
}
