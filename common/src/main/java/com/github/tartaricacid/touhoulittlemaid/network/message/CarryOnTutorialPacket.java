package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarryOnInteraction;
import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/** 服务端询问本次交互能否显示教程，客户端返回本地气泡开关。 */
public record CarryOnTutorialPacket(int requestId, boolean enabled) implements CustomPacketPayload {
    public static final Type<CarryOnTutorialPacket> TYPE = new Type<>(modLoc("carry_on_tutorial"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CarryOnTutorialPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CarryOnTutorialPacket::requestId,
            ByteBufCodecs.BOOL, CarryOnTutorialPacket::enabled, CarryOnTutorialPacket::new);

    public static void handle(CarryOnTutorialPacket packet, IPacketContext context) {
        if (context.isClientbound()) {
            context.enqueueWork(() -> ClientPacketHandlers.handle(packet));
        } else {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) {
                    CarryOnInteraction.onTutorialReply(player, packet);
                }
            });
        }
    }

    @Override
    public Type<CarryOnTutorialPacket> type() {
        return TYPE;
    }
}
