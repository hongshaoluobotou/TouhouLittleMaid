package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.entity.IEntityHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * NeoForge 端的实体扩展实现。
 */
public final class NeoForgeEntityHelper implements IEntityHelper {
    @SuppressWarnings("deprecation")
    @Override
    public <T> boolean registerDataSerializer(Identifier id, EntityDataSerializer<T> serializer) {
        // NeoForge 需要在模组总线上注册实体数据序列化器，见 InitEntitiesNeoForge
        return false;
    }

    @Override
    public void writeSpawnData(Object entity, RegistryFriendlyByteBuf buffer) {
        if (entity instanceof IEntityWithComplexSpawn complexSpawn) {
            complexSpawn.writeSpawnData(buffer);
        }
    }
}
