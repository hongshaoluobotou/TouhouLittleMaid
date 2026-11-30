package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/**
 * 与扫帚骑乘有关的消息，从服务端到客户端
 */
public record OpenPlayerInventoryPackage(int action) implements CustomPacketPayload {
    public static final int OPEN_PLAYER_INVENTORY = 0;
    public static final CustomPacketPayload.Type<OpenPlayerInventoryPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("open_player_inventory"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlayerInventoryPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenPlayerInventoryPackage::action,
            OpenPlayerInventoryPackage::new
    );

    public static void handle(OpenPlayerInventoryPackage message, IPacketContext context) {
        if (context.isClientbound()) {
            context.enqueueWork(() -> ClientPacketHandlers.handle(message));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
