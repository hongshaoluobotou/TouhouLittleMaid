package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;


import com.github.tartaricacid.touhoulittlemaid.platform.attachment.AttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentType;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.neoforged.neoforge.attachment.AttachmentType;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * NeoForge 端的附加数据实现，直接包装 {@link AttachmentType}。
 */
public final class NeoForgeAttachmentHelper implements IAttachmentHelper {
    @Override
    public String attachmentsNbtKey() {
        // 与 NeoForge 实体附加数据序列化使用的键一致
        return AttachmentHelper.ATTACHMENTS_NBT_KEY;
    }

    @Override
    public <T> Builder<T> builder(String name, Supplier<T> defaultValue) {
        return new NeoForgeBuilder<>(name, defaultValue);
    }

    @Override
    @Nullable
    public <T> T getData(EntityAccess entity, IAttachmentType<T> type) {
        return ((Entity) entity).getData(neo(type));
    }

    @Override
    @Nullable
    public <T> T getExistingData(EntityAccess entity, IAttachmentType<T> type) {
        return ((Entity) entity).getExistingDataOrNull(neo(type));
    }

    @Override
    public <T> void setData(EntityAccess entity, IAttachmentType<T> type, T data) {
        ((Entity) entity).setData(neo(type), data);
    }

    @Override
    public <T> boolean hasData(EntityAccess entity, IAttachmentType<T> type) {
        return ((Entity) entity).hasData(neo(type));
    }

    @Override
    public <T> void removeData(EntityAccess entity, IAttachmentType<T> type) {
        ((Entity) entity).removeData(neo(type));
    }

    @SuppressWarnings("unchecked")
    private static <T> AttachmentType<T> neo(IAttachmentType<T> type) {
        if (type instanceof NeoAttachmentType<T> neoType) {
            return neoType.delegate();
        }
        throw new IllegalArgumentException("不是 NeoForge 端的附加数据类型: " + type);
    }

    public record NeoAttachmentType<T>(AttachmentType<T> delegate, Supplier<T> defaultValue) implements IAttachmentType<T> {
        @Override
        public Supplier<T> defaultValue() {
            return this.defaultValue;
        }

        @Override
        public com.mojang.serialization.Codec<T> codec() {
            return null;
        }

        @Override
        public StreamCodec<?, T> streamCodec() {
            return null;
        }

        @Override
        public boolean isSynced() {
            return true;
        }
    }

    private static final class NeoForgeBuilder<T> implements Builder<T> {
        private final String name;
        private final Supplier<T> defaultValueSupplier;
        private final AttachmentType.Builder<T> builder;
        private MapCodec<T> mapCodec;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

        private NeoForgeBuilder(String name, Supplier<T> defaultValue) {
            this.name = name;
            this.defaultValueSupplier = defaultValue;
            this.builder = AttachmentType.builder(defaultValue);
        }

        @Override
        public Builder<T> serialize(MapCodec<T> codec) {
            this.mapCodec = codec;
            return this;
        }

        @Override
        public Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        @Override
        public IAttachmentType<T> build() {
            if (this.mapCodec != null) {
                this.builder.serialize(this.mapCodec);
            }
            if (this.streamCodec != null) {
                this.builder.sync(this.streamCodec);
            }
            NeoAttachmentType<T> result = new NeoAttachmentType<>(this.builder.build(), this.defaultValueSupplier);
            // NeoForge 必须在 RegisterEvent 触发前登记，构建时立即收集
            NeoForgeAttachments.register(this.name, result);
            return result;
        }
    }
}
