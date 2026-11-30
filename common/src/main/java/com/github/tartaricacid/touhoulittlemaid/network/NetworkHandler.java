package com.github.tartaricacid.touhoulittlemaid.network;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * 网络包发送辅助。
 *
 * <p>具体发送实现由各加载器通过 {@link Platform#get().getNetworkHelper()} 提供，
 * 注册逻辑（载荷注册、客户端处理器）位于各加载器模块。
 */
public final class NetworkHandler {
    private NetworkHandler() {
    }

    /**
     * 客户端向服务端发送数据包
     */
    public static void sendToServer(CustomPacketPayload payload) {
        Platform.get().getNetworkHelper().sendToServer(payload);
    }

    /**
     * 向单个玩家发送
     */
    public static void sendToClientPlayer(CustomPacketPayload payload, ServerPlayer player) {
        Platform.get().getNetworkHelper().sendToPlayer(payload, player);
    }

    /**
     * 向正在追踪该实体的玩家（以及实体自身）发送
     */
    public static void sendToNearby(Entity entity, CustomPacketPayload toSend) {
        if (entity.level() instanceof ServerLevel) {
            Platform.get().getNetworkHelper().sendToTrackingEntity(toSend, entity);
        }
    }

    /**
     * 向实体附近指定半径内的玩家发送
     */
    public static void sendToNearby(Entity entity, CustomPacketPayload toSend, int distance) {
        if (entity.level() instanceof ServerLevel serverLevel) {
            BlockPos pos = entity.blockPosition();
            Platform.get().getNetworkHelper().sendToNear(serverLevel, pos.getX(), pos.getY(), pos.getZ(),
                    distance, toSend);
        }
    }
}
