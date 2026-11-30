package com.github.tartaricacid.touhoulittlemaid.platform.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Supplier;

/**
 * 跨加载器的实体/玩家附加数据描述。
 *
 * <p>NeoForge 使用 {@code AttachmentType}，Fabric 使用 data attachment API，两者能力一致。
 * 公共代码通过 {@link com.github.tartaricacid.touhoulittlemaid.platform.Platform#getAttachmentHelper()} 使用。
 *
 * @param <T> 数据类型
 */
public interface IAttachmentType<T> {
    /**
     * @return 默认值提供器
     */
    Supplier<T> defaultValue();

    /**
     * @return 持久化编解码器，可为 {@code null}
     */
    Codec<T> codec();

    /**
     * @return 网络同步编解码器，可为 {@code null}
     */
    StreamCodec<?, T> streamCodec();

    /**
     * @return 是否跨网络同步
     */
    boolean isSynced();
}
