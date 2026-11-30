package com.github.tartaricacid.touhoulittlemaid.platform.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

/**
 * 跨加载器的实体扩展点。
 *
 * <p>两端对实体数据序列化器与自定义生成数据的支持方式不同：
 * NeoForge 使用独立的 {@code ENTITY_DATA_SERIALIZERS} 注册表与 {@code IEntityWithComplexSpawn}，
 * Fabric 端使用 vanilla 的 {@code EntityDataSerializers} 以及等价的自定义生成数据机制。
 */
public interface IEntityHelper {
    /**
     * 注册实体数据序列化器
     *
     * @param id         注册名，两端必须完全一致（Fabric 的注册名会参与登录期的注册表同步）
     * @param serializer 序列化器实例
     * @return 是否注册成功；不支持的平台返回 {@code false}
     */
    <T> boolean registerDataSerializer(Identifier id, EntityDataSerializer<T> serializer);

    /**
     * 向实体的自定义生成数据流写入额外数据。只有实现了自定义生成数据接口的实体会被写入。
     */
    void writeSpawnData(Object entity, RegistryFriendlyByteBuf buffer);
}
