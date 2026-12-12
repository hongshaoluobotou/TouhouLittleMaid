package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * NeoForge 端的包处理上下文。
 */
public record NeoForgePacketContext(IPayloadContext delegate) implements IPacketContext {
    @Override
    public boolean isClientbound() {
        return this.delegate.flow().isClientbound();
    }

    @Override
    public void enqueueWork(Runnable runnable) {
        this.delegate.enqueueWork(runnable);
    }

    @Override
    public Player player() {
        return this.delegate.player();
    }

    @Override
    public Object unwrap() {
        return this.delegate;
    }
}
