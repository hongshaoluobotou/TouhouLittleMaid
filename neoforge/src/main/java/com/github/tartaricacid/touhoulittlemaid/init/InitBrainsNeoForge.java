package com.github.tartaricacid.touhoulittlemaid.init;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.entity.schedule.Activity;
import net.neoforged.bus.api.IEventBus;

/**
 * NeoForge 端的环境属性注册。
 */
public final class InitBrainsNeoForge {
    private InitBrainsNeoForge() {
    }

    /**
     * 环境属性已由公共的 {@link InitBrains} 注册，这里只确保类被加载
     */
    public static void register(IEventBus bus) {
        InitBrains.MAID_DAY_SHIFT_ACTIVITY.getId();
    }

    @SuppressWarnings("unchecked")
    public static EnvironmentAttribute<Activity> dayShift() {
        return (EnvironmentAttribute<Activity>) InitBrains.MAID_DAY_SHIFT_ACTIVITY.get();
    }

    @SuppressWarnings("unchecked")
    public static EnvironmentAttribute<Activity> nightShift() {
        return (EnvironmentAttribute<Activity>) InitBrains.MAID_NIGHT_SHIFT_ACTIVITY.get();
    }

    @SuppressWarnings("unchecked")
    public static EnvironmentAttribute<Activity> allDay() {
        return (EnvironmentAttribute<Activity>) InitBrains.MAID_ALL_DAY_ACTIVITY.get();
    }
}
