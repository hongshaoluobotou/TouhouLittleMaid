package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.Executor;

/**
 * Fabric 端的包处理上下文。
 */
public record FabricPacketContext(boolean clientbound, Player player, Executor executor) implements IPacketContext {
    @Override
    public boolean isClientbound() {
        return this.clientbound;
    }

    @Override
    public void enqueueWork(Runnable runnable) {
        this.executor.execute(runnable);
    }

    @Override
    public Object unwrap() {
        return this;
    }
}
