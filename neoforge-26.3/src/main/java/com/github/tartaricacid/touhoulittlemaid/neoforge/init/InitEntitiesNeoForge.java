package com.github.tartaricacid.touhoulittlemaid.neoforge.init;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * NeoForge 端的实体相关注册：实体数据序列化器与生成位置。
 */
@EventBusSubscriber(modid = ModInfo.MOD_ID)
public final class InitEntitiesNeoForge {
    private static final DeferredRegister<EntityDataSerializer<?>> DATA_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, ModInfo.MOD_ID);

    private InitEntitiesNeoForge() {
    }

    /**
     * 注册实体数据序列化器
     */
    public static void registerSerializers(net.neoforged.bus.api.IEventBus bus) {
        DATA_SERIALIZERS.register("maid_chat_bubble", () -> ChatBubbleRegister.INSTANCE);
        DATA_SERIALIZERS.register(bus);
    }

    @SubscribeEvent
    public static void addEntitySpawnPlacement(RegisterSpawnPlacementsEvent event) {
        event.register(
                InitEntities.FAIRY.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                EntityFairy::checkFairySpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
}
