package com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;

public class ProgressChatBubbleData implements IChatBubbleData {
    public static final Identifier ID = IdentifierUtil.modLoc("progress");

    private final int existTick;
    private final Identifier bg;
    private final int priority;
    private final Component text;
    private final int barBackgroundColor;
    private final int barForegroundColor;
    private final double progress;
    private final boolean alignCenter;


    private ProgressChatBubbleData(
            int existTick, Identifier bg, int priority, Component text,
            int barBackgroundColor, int barForegroundColor,
            double progress, boolean alignCenter
    ) {
        this.existTick = existTick;
        this.bg = bg;
        this.priority = priority;
        this.text = text;
        this.barBackgroundColor = barBackgroundColor;
        this.barForegroundColor = barForegroundColor;
        this.progress = progress;
        this.alignCenter = alignCenter;
    }

    public static ProgressChatBubbleData create(
            int existTick, Identifier bg, int priority, Component text,
            int barBackgroundColor, int barForegroundColor, double progress,
            boolean alignCenter
    ) {
        return new ProgressChatBubbleData(
                existTick, bg, priority, text,
                barBackgroundColor, barForegroundColor,
                progress, alignCenter
        );
    }

    public static ProgressChatBubbleData create(
            Component text, int barBackgroundColor,
            int barForegroundColor, double progress, boolean alignCenter
    ) {
        return new ProgressChatBubbleData(
                DEFAULT_EXIST_TICK, TYPE_2, DEFAULT_PRIORITY,
                text, barBackgroundColor,
                barForegroundColor, progress, alignCenter
        );
    }

    @Override
    public int existTick() {
        return this.existTick;
    }

    @Override
    public Identifier id() {
        return ID;
    }

    @Override
    public int priority() {
        return this.priority;
    }

    /**
     * @return bg
     */
    public Identifier bg() {
        return this.bg;
    }

    /**
     * @return text
     */
    public Component text() {
        return this.text;
    }

    /**
     * @return barBackgroundColor
     */
    public int barBackgroundColor() {
        return this.barBackgroundColor;
    }

    /**
     * @return barForegroundColor
     */
    public int barForegroundColor() {
        return this.barForegroundColor;
    }

    /**
     * @return progress
     */
    public double progress() {
        return this.progress;
    }

    /**
     * @return alignCenter
     */
    public boolean alignCenter() {
        return this.alignCenter;
    }

    public static class ProgressChatSerializer implements IChatBubbleData.ChatSerializer {
        @Override
        public IChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            // 往客户端同步的数据里，不需要同步 existTick 和 priority，这两个数据仅在服务端有效
            return new ProgressChatBubbleData(
                    DEFAULT_EXIST_TICK, buf.readIdentifier(), DEFAULT_PRIORITY,
                    buf.readLenientJsonWithCodec(ComponentSerialization.CODEC),
                    buf.readInt(), buf.readInt(), buf.readDouble(), buf.readBoolean()
            );
        }

        @Override
        public void writeToBuff(FriendlyByteBuf buf, IChatBubbleData data) {
            ProgressChatBubbleData textChat = (ProgressChatBubbleData) data;
            buf.writeIdentifier(textChat.bg);
            buf.writeJsonWithCodec(ComponentSerialization.CODEC, textChat.text);
            buf.writeInt(textChat.barBackgroundColor);
            buf.writeInt(textChat.barForegroundColor);
            buf.writeDouble(textChat.progress);
            buf.writeBoolean(textChat.alignCenter);
        }
    }
}
