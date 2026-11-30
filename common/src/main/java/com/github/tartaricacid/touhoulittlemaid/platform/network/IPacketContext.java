package com.github.tartaricacid.touhoulittlemaid.platform.network;

import net.minecraft.world.entity.player.Player;

/**
 * 跨加载器的客户端数据包处理上下文。
 *
 * <p>NeoForge 端包装 {@code IPayloadContext}，Fabric 端包装
 * {@code ServerPlayNetworking.Context} / {@code ClientPlayNetworking.Context}。
 */
public interface IPacketContext {
    /**
     * @return 是否为服务端发往客户端的包
     */
    boolean isClientbound();

    /**
     * 在主线程上执行任务
     */
    void enqueueWork(Runnable runnable);

    /**
     * @return 与当前连接关联的玩家
     */
    Player player();

    /**
     * @return 原始加载器上下文对象
     */
    Object unwrap();
}
