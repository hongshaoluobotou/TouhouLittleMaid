package com.github.tartaricacid.touhoulittlemaid.platform.attachment;

import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityAccess;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 跨加载器的附加数据构建器与访问入口。
 *
 * <p>公共代码使用 {@link Platform#get().getAttachmentHelper()} 取得具体实现。
 */
public interface IAttachmentHelper {
    /**
     * 创建一个附加数据构建器
     *
     * @param name 注册名，最终会带上模组命名空间；两端必须保持一致，否则存档无法读取
     */
    <T> Builder<T> builder(String name, Supplier<T> defaultValue);

    /**
     * 附加数据在实体 NBT 中的根键名，由各加载器的序列化实现决定
     * （NeoForge 为 {@code neoforge:attachments}，Fabric 为 {@code fabric:attachments}）。
     * 手工构造或读取附加数据 NBT 时必须使用该键，否则数据无法回读。
     */
    String attachmentsNbtKey();

    /**
     * 读取附加数据；不存在时返回默认值
     */
    @Nullable
    <T> T getData(EntityAccess entity, IAttachmentType<T> type);

    /**
     * 读取附加数据；不存在时返回 {@code null}
     */
    @Nullable
    <T> T getExistingData(EntityAccess entity, IAttachmentType<T> type);

    /**
     * 写入附加数据
     */
    <T> void setData(EntityAccess entity, IAttachmentType<T> type, T data);

    /**
     * 判断是否存在附加数据
     */
    <T> boolean hasData(EntityAccess entity, IAttachmentType<T> type);

    /**
     * 移除附加数据
     */
    <T> void removeData(EntityAccess entity, IAttachmentType<T> type);

    /**
     * 附加数据构建器
     */
    interface Builder<T> {
        Builder<T> serialize(MapCodec<T> codec);

        Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec);

        IAttachmentType<T> build();
    }

    /**
     * 便于实现的附加数据描述基类
     */
    abstract class SimpleAttachmentType<T> implements IAttachmentType<T> {
        private final Supplier<T> defaultValue;
        @Nullable
        private final MapCodec<T> mapCodec;
        @Nullable
        private final StreamCodec<?, T> streamCodec;

        protected SimpleAttachmentType(Supplier<T> defaultValue, @Nullable MapCodec<T> mapCodec,
                                       @Nullable StreamCodec<?, T> streamCodec) {
            this.defaultValue = defaultValue;
            this.mapCodec = mapCodec;
            this.streamCodec = streamCodec;
        }

        @Override
        public Supplier<T> defaultValue() {
            return this.defaultValue;
        }

        @Override
        @Nullable
        public com.mojang.serialization.Codec<T> codec() {
            return this.mapCodec == null ? null : this.mapCodec.codec();
        }

        @Nullable
        public MapCodec<T> mapCodec() {
            return this.mapCodec;
        }

        @Override
        @Nullable
        public StreamCodec<?, T> streamCodec() {
            return this.streamCodec;
        }

        @Override
        public boolean isSynced() {
            return this.streamCodec != null;
        }
    }

    /**
     * 通用的构建器实现
     */
    final class SimpleBuilder<T> implements Builder<T> {
        private final Supplier<T> defaultValue;
        @Nullable
        private MapCodec<T> mapCodec;
        @Nullable
        private StreamCodec<?, T> streamCodec;

        public SimpleBuilder(Supplier<T> defaultValue) {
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
        public IAttachmentType<T> build() {
            return new SimpleAttachmentType<>(this.defaultValue, this.mapCodec, this.streamCodec) {
            };
        }
    }

    /**
     * 未使用占位，保持 Map 引用以避免误删导入
     */
    static Map<String, Object> emptyRegistry() {
        return Maps.newHashMap();
    }

    /**
     * 空实现，便于 Fabric 端临时返回
     */
    static <T> IAttachmentType<T> noop(Supplier<T> defaultValue) {
        return new SimpleAttachmentType<>(defaultValue, null, null) {
        };
    }

    /**
     * 根据世界判断是否客户端
     */
    static boolean isClient(Level level) {
        return level.isClientSide();
    }
}
