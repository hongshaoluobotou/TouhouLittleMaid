package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.fabric.compat.viafabricplus.ViaFabricPlusCompat;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class ViaFabricPlusConnectionMixin {
    @Inject(method = "channelActive", at = @At("TAIL"))
    private void touhouLittleMaid$applyViaCompatibility(ChannelHandlerContext context, CallbackInfo ci) {
        ViaFabricPlusCompat.onChannelActive(context.channel());
    }
}
