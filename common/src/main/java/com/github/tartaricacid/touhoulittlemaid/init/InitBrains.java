package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.sensor.MaidHostilesSensor;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.sensor.MaidNearestLivingEntitySensor;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.sensor.MaidPickupEntitiesSensor;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.edible.MaidEdibleBlockAction;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;
import java.util.Optional;

/**
 * 女仆 AI 相关的注册表条目。
 */
public final class InitBrains {
    public static final RegistryObject<Activity> RIDE_IDLE = InitHelper.register(BuiltInRegistries.ACTIVITY,
            "ride_idle", id -> new Activity("tlm_ride_idle"));
    public static final RegistryObject<Activity> RIDE_WORK = InitHelper.register(BuiltInRegistries.ACTIVITY,
            "ride_work", id -> new Activity("tlm_ride_work"));
    public static final RegistryObject<Activity> RIDE_REST = InitHelper.register(BuiltInRegistries.ACTIVITY,
            "ride_rest", id -> new Activity("tlm_ride_rest"));

    public static final RegistryObject<MemoryModuleType<List<Entity>>> VISIBLE_PICKUP_ENTITIES =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.MEMORY_MODULE_TYPE, "visible_pickup_entities",
                    id -> new MemoryModuleType<List<Entity>>(Optional.empty())));
    public static final RegistryObject<MemoryModuleType<PositionTracker>> TARGET_POS =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.MEMORY_MODULE_TYPE, "target_pos",
                    id -> new MemoryModuleType<PositionTracker>(Optional.empty())));
    public static final RegistryObject<MemoryModuleType<MaidEdibleBlockAction>> MAID_EDIBLE_BLOCK_ACTION =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.MEMORY_MODULE_TYPE, "maid_edible_block_action",
                    id -> new MemoryModuleType<MaidEdibleBlockAction>(Optional.empty())));

    public static final RegistryObject<SensorType<MaidNearestLivingEntitySensor>> MAID_NEAREST_LIVING_ENTITY_SENSOR =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.SENSOR_TYPE, "maid_nearest_living_entity",
                    id -> new SensorType<>(MaidNearestLivingEntitySensor::new)));
    public static final RegistryObject<SensorType<MaidHostilesSensor>> MAID_HOSTILES_SENSOR =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.SENSOR_TYPE, "maid_hostiles",
                    id -> new SensorType<>(MaidHostilesSensor::new)));
    public static final RegistryObject<SensorType<MaidPickupEntitiesSensor>> MAID_PICKUP_ENTITIES_SENSOR =
            InitHelper.cast(InitHelper.register(BuiltInRegistries.SENSOR_TYPE, "maid_pickup_entities",
                    id -> new SensorType<>(MaidPickupEntitiesSensor::new)));

    /**
     * 环境属性需要各加载器分别注册（NeoForge 使用 DeferredRegister，Fabric 使用 Registry.register）。
     * 公共代码只提供构造方法。
     */
    /**
     * 女仆白天作息的环境属性
     */
    public static final com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject<net.minecraft.world.attribute.EnvironmentAttribute<?>> MAID_DAY_SHIFT_ACTIVITY =
            InitHelper.register(net.minecraft.core.registries.BuiltInRegistries.ENVIRONMENT_ATTRIBUTE,
                    "gameplay/maid_day_shift_activity", id -> maidDayShiftActivity());
    /**
     * 女仆夜班作息的环境属性
     */
    public static final com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject<net.minecraft.world.attribute.EnvironmentAttribute<?>> MAID_NIGHT_SHIFT_ACTIVITY =
            InitHelper.register(net.minecraft.core.registries.BuiltInRegistries.ENVIRONMENT_ATTRIBUTE,
                    "gameplay/maid_night_shift_activity", id -> maidNightShiftActivity());
    /**
     * 女仆全天作息的环境属性
     */
    public static final com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject<net.minecraft.world.attribute.EnvironmentAttribute<?>> MAID_ALL_DAY_ACTIVITY =
            InitHelper.register(net.minecraft.core.registries.BuiltInRegistries.ENVIRONMENT_ATTRIBUTE,
                    "gameplay/maid_all_day_activity", id -> maidAllDayActivity());

    public static net.minecraft.world.attribute.EnvironmentAttribute<Activity> maidDayShiftActivity() {
        return net.minecraft.world.attribute.EnvironmentAttribute
                .builder(net.minecraft.world.attribute.AttributeTypes.ACTIVITY)
                .defaultValue(Activity.IDLE)
                .build();
    }

    public static net.minecraft.world.attribute.EnvironmentAttribute<Activity> maidNightShiftActivity() {
        return net.minecraft.world.attribute.EnvironmentAttribute
                .builder(net.minecraft.world.attribute.AttributeTypes.ACTIVITY)
                .defaultValue(Activity.IDLE)
                .build();
    }

    public static net.minecraft.world.attribute.EnvironmentAttribute<Activity> maidAllDayActivity() {
        return net.minecraft.world.attribute.EnvironmentAttribute
                .builder(net.minecraft.world.attribute.AttributeTypes.ACTIVITY)
                .defaultValue(Activity.WORK)
                .build();
    }

    private InitBrains() {
    }
}
