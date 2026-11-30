package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.item.*;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityDanmaku;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityThrowPowerPoint;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.MaidFishingHook;
import com.github.tartaricacid.touhoulittlemaid.platform.entity.EntityExtensions;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.entity.EntityType;

/**
 * 实体类型与实体数据序列化器注册。
 */
public final class InitEntities {
    public static final RegistryObject<EntityType<EntityMaid>> MAID = registerType("maid", () -> EntityMaid.TYPE);
    public static final RegistryObject<EntityType<EntityFairy>> FAIRY = registerType("fairy", () -> EntityFairy.TYPE);
    public static final RegistryObject<EntityType<EntityChair>> CHAIR = registerType("chair", () -> EntityChair.TYPE);
    public static final RegistryObject<EntityType<EntityBroom>> BROOM = registerType("broom", () -> EntityBroom.TYPE);
    public static final RegistryObject<EntityType<EntityBox>> BOX = registerType("box", () -> EntityBox.TYPE);
    public static final RegistryObject<EntityType<EntitySit>> SIT = registerType("sit", () -> EntitySit.TYPE);
    public static final RegistryObject<EntityType<EntityTombstone>> TOMBSTONE = registerType("tombstone", () -> EntityTombstone.TYPE);
    public static final RegistryObject<EntityType<MaidFishingHook>> FISHING_HOOK = registerType("fishing_hook", () -> MaidFishingHook.TYPE);
    public static final RegistryObject<EntityType<EntityDanmaku>> DANMAKU = registerType("danmaku", () -> EntityDanmaku.TYPE);
    public static final RegistryObject<EntityType<EntityExtinguishingAgent>> EXTINGUISHING_AGENT =
            registerType("extinguishing_agent", () -> EntityExtinguishingAgent.TYPE);
    public static final RegistryObject<EntityType<EntityPowerPoint>> POWER_POINT = registerType("power_point", () -> EntityPowerPoint.TYPE);
    public static final RegistryObject<EntityType<EntityThrowPowerPoint>> THROW_POWER_POINT =
            registerType("throw_power_point", () -> EntityThrowPowerPoint.TYPE);

    /**
     * 女仆聊天气泡的实体数据序列化器。注册名两端必须一致（Fabric 会参与登录期的注册表同步）。
     */
    public static final EntityDataSerializer<?> MAID_CHAT_BUBBLE_DATA_SERIALIZERS = registerDataSerializer();

    private InitEntities() {
    }

    private static <T extends EntityType<?>> RegistryObject<T> registerType(String name, java.util.function.Supplier<T> factory) {
        return InitHelper.cast(InitHelper.register(BuiltInRegistries.ENTITY_TYPE, name, factory::get));
    }

    private static EntityDataSerializer<?> registerDataSerializer() {
        EntityExtensions.registerDataSerializer(IdentifierUtil.modLoc("maid_chat_bubble"), ChatBubbleRegister.INSTANCE);
        return ChatBubbleRegister.INSTANCE;
    }
}
