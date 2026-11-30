package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentType;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Fabric 端的附加数据实现，基于 {@code fabric-data-attachment-api-v1}。
 */
public final class FabricAttachmentHelper implements IAttachmentHelper {
    private static final java.util.Map<String, IAttachmentType<?>> TYPES = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public String attachmentsNbtKey() {
        // 与 fabric-data-attachment-api-v1 实体序列化使用的键一致
        return AttachmentTarget.NBT_ATTACHMENT_KEY;
    }

    @Override
    public <T> Builder<T> builder(String name, Supplier<T> defaultValue) {
        return new FabricBuilder<>(name, defaultValue);
    }

    @Override
    @Nullable
    public <T> T getData(EntityAccess entity, IAttachmentType<T> type) {
        // 与 NeoForge getData 一致：首次读取必须把默认值挂到实体上。
        // 玩家计数等可变数据由调用方原地修改，返回临时默认对象会让修改直接丢失。
        return ((AttachmentTarget) entity).getAttachedOrCreate(fabric(type));
    }

    @Override
    @Nullable
    public <T> T getExistingData(EntityAccess entity, IAttachmentType<T> type) {
        return ((AttachmentTarget) entity).getAttached(fabric(type));
    }

    @Override
    public <T> void setData(EntityAccess entity, IAttachmentType<T> type, T data) {
        ((AttachmentTarget) entity).setAttached(fabric(type), data);
    }

    @Override
    public <T> boolean hasData(EntityAccess entity, IAttachmentType<T> type) {
        return ((AttachmentTarget) entity).hasAttached(fabric(type));
    }

    @Override
    public <T> void removeData(EntityAccess entity, IAttachmentType<T> type) {
        ((AttachmentTarget) entity).removeAttached(fabric(type));
    }

    /**
     * 登记一个已创建的附加数据类型，使其可以被 {@link #fabric(IAttachmentType)} 解析。
     *
     * <p>Fabric 的附加数据在 {@code build()} 时立即注册，这里仅记录名称以便查找。
     */
    public static <T> void register(String name, IAttachmentType<T> type) {
        if (type instanceof FabricAttachmentType<T> fabricType) {
            TYPES.put(name, fabricType);
        }
    }

    /**
     * 按名称查找已注册的附加数据类型
     */
    @Nullable
    public static IAttachmentType<?> find(String name) {
        return TYPES.get(name);
    }

    @SuppressWarnings("unchecked")
    private static <T> AttachmentType<T> fabric(IAttachmentType<T> type) {
        if (type instanceof FabricAttachmentType<T> fabricType) {
            return fabricType.delegate();
        }
        throw new IllegalArgumentException("不是 Fabric 端的附加数据类型: " + type);
    }

    private record FabricAttachmentType<T>(AttachmentType<T> delegate,
                                           Supplier<T> defaultValue) implements IAttachmentType<T> {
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

    private static final class FabricBuilder<T> implements Builder<T> {
        private final String name;
        private final Supplier<T> defaultValue;
        private MapCodec<T> mapCodec;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

        private FabricBuilder(String name, Supplier<T> defaultValue) {
            this.name = name;
            this.defaultValue = defaultValue;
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
        @SuppressWarnings("UnstableApiUsage")
        public IAttachmentType<T> build() {
            AttachmentRegistry.Builder<T> builder = AttachmentRegistry.<T>builder()
                    .initializer(this.defaultValue::get);
            if (this.mapCodec != null) {
                builder.persistent(this.mapCodec.codec());
            }
            if (this.streamCodec != null) {
                builder.syncWith(this.streamCodec, (value, player) -> true);
            }
            AttachmentType<T> type = builder.buildAndRegister(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, this.name));
            FabricAttachmentType<T> result = new FabricAttachmentType<>(type, this.defaultValue);
            register(this.name, result);
            return result;
        }
    }
}
