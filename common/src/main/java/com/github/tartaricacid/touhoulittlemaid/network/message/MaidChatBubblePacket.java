package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollectionStream;
import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/** 以剩余毫秒数传递气泡，避免依赖服务端与客户端的时钟同步。 */
public record MaidChatBubblePacket(UUID maidId, boolean carriedSnapshot, ChatBubbleDataCollection remaining) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MaidChatBubblePacket> TYPE = new CustomPacketPayload.Type<>(modLoc("maid_chat_bubble"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MaidChatBubblePacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            MaidChatBubblePacket::maidId,
            ByteBufCodecs.BOOL,
            MaidChatBubblePacket::carriedSnapshot,
            new ChatBubbleDataCollectionStream(),
            MaidChatBubblePacket::remaining,
            MaidChatBubblePacket::new
    );

    public static void handle(MaidChatBubblePacket message, IPacketContext context) {
        if (context.isClientbound()) {
            context.enqueueWork(() -> ClientPacketHandlers.handle(message));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
