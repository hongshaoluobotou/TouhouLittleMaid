package com.github.tartaricacid.touhoulittlemaid.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/**
 * 狐狸卷轴记录的坐标信息。
 */
public record TrackInfo(String dimension, BlockPos position) {
    public static final Codec<TrackInfo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("dimension").forGetter(TrackInfo::dimension),
            BlockPos.CODEC.fieldOf("position").forGetter(TrackInfo::position)
    ).apply(instance, TrackInfo::new));

    public static final StreamCodec<ByteBuf, TrackInfo> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TrackInfo::dimension,
            BlockPos.STREAM_CODEC, TrackInfo::position,
            TrackInfo::new
    );
}
