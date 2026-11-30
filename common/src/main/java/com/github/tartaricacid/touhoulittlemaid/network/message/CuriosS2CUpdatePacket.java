package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

public record CuriosS2CUpdatePacket(int page) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CuriosS2CUpdatePacket> TYPE = new CustomPacketPayload.Type<>(modLoc("curios_update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CuriosS2CUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CuriosS2CUpdatePacket::page,
            CuriosS2CUpdatePacket::new
    );

    public static void handle(CuriosS2CUpdatePacket message, IPacketContext context) {
        if (context.isClientbound()) {
            context.enqueueWork(() -> ClientPacketHandlers.handle(message));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
