package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.entity.IEntityHelper;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

/**
 * Fabric 端的实体扩展实现。
 *
 * <p>vanilla 的 {@code EntityDataSerializers.registerSerializer} 只接受 vanilla 调用，
 * 因此 Fabric 端改走 {@link FabricEntityDataRegistry}。
 */
public final class FabricEntityHelper implements IEntityHelper {
    @Override
    public <T> boolean registerDataSerializer(Identifier id, EntityDataSerializer<T> serializer) {
        // 这个注册名会参与登录期的注册表同步（ClientRegistrySyncHandler），服务端与客户端必须注册出
        // 完全相同的 id，否则客户端会以 "Registry entry ... is missing from local registry" 拒绝连接。
        // 因此只能用固定的常量 id，不能带 identityHashCode / 随机数这类 JVM 相关的后缀。
        if (FabricEntityDataRegistry.getId(serializer) != null) {
            return false;
        }
        FabricEntityDataRegistry.register(id, serializer);
        return true;
    }

    @Override
    public void writeSpawnData(Object entity, RegistryFriendlyByteBuf buffer) {
        // TODO 迁移实体时接入 Fabric 端的自定义生成数据机制
    }
}
