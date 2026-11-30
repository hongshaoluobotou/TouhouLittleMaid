package com.github.tartaricacid.touhoulittlemaid.platform.entity;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;

/**
 * 实体扩展入口，委托给当前加载器的 {@link IEntityHelper}。
 */
public final class EntityExtensions {
    private EntityExtensions() {
    }

    /**
     * 注册实体数据序列化器
     */
    public static <T> boolean registerDataSerializer(Identifier id, EntityDataSerializer<T> serializer) {
        return Platform.get().getEntityHelper().registerDataSerializer(id, serializer);
    }
}
