package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.attribute.AttributeTypes;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Locale;
import java.util.function.IntFunction;

/**
 * 女仆日程表模式。
 *
 * <p>环境属性由各加载器注册，这里通过注册表按名称查找，避免公共代码依赖具体注册方式。
 */
public enum MaidSchedule implements StringRepresentable {
    // 日程表的模式
    DAY("gameplay/maid_day_shift_activity"),
    NIGHT("gameplay/maid_night_shift_activity"),
    ALL("gameplay/maid_all_day_activity");

    public static final IntFunction<MaidSchedule> BY_ID = ByIdMap.continuous(MaidSchedule::ordinal, MaidSchedule.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<MaidSchedule> CODEC = StringRepresentable.fromEnum(MaidSchedule::values);
    public static final StreamCodec<ByteBuf, MaidSchedule> STREAM_CODEC = ByteBufCodecs.idMapper(MaidSchedule.BY_ID, MaidSchedule::ordinal);

    private final String attributePath;

    MaidSchedule(String attributePath) {
        this.attributePath = attributePath;
    }

    /**
     * @return 该日程对应的环境属性
     */
    public EnvironmentAttribute<Activity> getEnvironmentAttribute() {
        var key = net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ENVIRONMENT_ATTRIBUTE,
                com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc(this.attributePath));
        EnvironmentAttribute<?> attribute = BuiltInRegistries.ENVIRONMENT_ATTRIBUTE.getValue(key);
        if (attribute instanceof EnvironmentAttribute<?> value && value.defaultValue() instanceof Activity) {
            @SuppressWarnings("unchecked")
            EnvironmentAttribute<Activity> casted = (EnvironmentAttribute<Activity>) value;
            return casted;
        }
        return EnvironmentAttribute.builder(AttributeTypes.ACTIVITY).defaultValue(Activity.IDLE).build();
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ENGLISH);
    }
}
