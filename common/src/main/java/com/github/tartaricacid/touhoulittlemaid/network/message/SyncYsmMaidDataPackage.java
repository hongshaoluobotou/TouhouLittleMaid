package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import com.github.tartaricacid.touhoulittlemaid.util.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

public record SyncYsmMaidDataPackage(int entityId, String rouletteAnim, boolean isRouletteAnimPlaying,
                                     Object2FloatOpenHashMap<String> roamingVars) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncYsmMaidDataPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("sync_ysm_maid_data"));
    public static final StreamCodec<ByteBuf, SyncYsmMaidDataPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncYsmMaidDataPackage::entityId,
            ByteBufCodecs.STRING_UTF8,
            SyncYsmMaidDataPackage::rouletteAnim,
            ByteBufCodecs.BOOL,
            SyncYsmMaidDataPackage::isRouletteAnimPlaying,
            ByteBufUtils.OBJECT_2_FLOAT_OPEN_HASH_MAP_CODEC,
            SyncYsmMaidDataPackage::roamingVars,
            SyncYsmMaidDataPackage::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncYsmMaidDataPackage message, IPacketContext context) {
        if (context.isClientbound()) {
            context.enqueueWork(() -> ClientPacketHandlers.handle(message));
        }
    }
}
