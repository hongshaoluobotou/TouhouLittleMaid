package com.github.tartaricacid.touhoulittlemaid.platform.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * 跨加载器的网络发送抽象。
 */
public interface INetworkHelper {
    /**
     * 发送给指定玩家
     */
    void sendToPlayer(CustomPacketPayload payload, ServerPlayer player);

    /**
     * 客户端向服务端发送数据包
     */
    void sendToServer(CustomPacketPayload payload);

    /**
     * 发送给正在追踪该实体的所有玩家（以及该实体自身，如果它是玩家）
     */
    void sendToTrackingEntity(CustomPacketPayload payload, Entity entity);

    /**
     * 发送给指定范围内的所有玩家
     */
    void sendToNear(ServerLevel level, double x, double y, double z, double radius, CustomPacketPayload payload);
}
