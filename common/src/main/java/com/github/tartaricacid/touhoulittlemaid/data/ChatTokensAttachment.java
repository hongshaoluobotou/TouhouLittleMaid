package com.github.tartaricacid.touhoulittlemaid.data;

import com.github.tartaricacid.touhoulittlemaid.config.subconfig.AIConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentType;

public class ChatTokensAttachment {
    public static final IAttachmentType<ChatTokensAttachment> TYPE = Platform.get().getAttachmentHelper().builder("chat_tokens", () -> new ChatTokensAttachment(0))
            .serialize(RecordCodecBuilder.mapCodec(ins -> ins.group(
                    Codec.INT.fieldOf("num").forGetter(o -> o.num)
            ).apply(ins, ChatTokensAttachment::new))).build();

    private int num;

    public ChatTokensAttachment(int num) {
        this.num = num;
    }

    public boolean canAdd() {
        return this.num < getMaxNum();
    }

    public void add(int num) {
        this.num = (int) Math.clamp((long) this.num + num, 0L, getMaxNum());
    }

    public void min(int num) {
        if (num <= this.num) {
            this.num -= num;
        } else {
            this.num = 0;
        }
    }

    public void set(int num) {
        this.num = Mth.clamp(num, 0, getMaxNum());
    }

    public int getMaxNum() {
        return AIConfig.MAX_TOKENS_PER_PLAYER.get();
    }

    public int get() {
        return this.num;
    }
}
