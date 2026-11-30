package com.github.tartaricacid.touhoulittlemaid.ai.manager.entity;

import com.google.common.collect.Lists;
import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

public record ChatClientInfo(String language, String name, List<String> description) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(language);
        buf.writeUtf(name);
        buf.writeVarInt(description.size());
        for (String line : description) {
            buf.writeUtf(line);
        }
    }

    public static ChatClientInfo decode(FriendlyByteBuf buf) {
        String language = buf.readUtf();
        String name = buf.readUtf();
        int size = buf.readVarInt();
        List<String> description = Lists.newArrayListWithExpectedSize(size);
        for (int i = 0; i < size; i++) {
            description.add(buf.readUtf());
        }
        return new ChatClientInfo(language, name, description);
    }

}
