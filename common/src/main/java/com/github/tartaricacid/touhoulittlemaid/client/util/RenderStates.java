package com.github.tartaricacid.touhoulittlemaid.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

import java.lang.reflect.Field;

/**
 * 渲染状态的跨加载器辅助。
 *
 * <p>NeoForge 给 {@link EntityRenderState} 补上了 {@code partialTick} 字段，
 * 原版（Fabric）则没有；Fabric 端由 mixin 注入同名字段，这里统一用反射读写，
 * 缺失时回退到当前帧的插值时间。
 */
public final class RenderStates {
    private static final Field PARTIAL_TICK;

    static {
        Field field = null;
        try {
            field = EntityRenderState.class.getField("partialTick");
        } catch (NoSuchFieldException ignored) {
            // 原版没有该字段，Fabric mixin 会在运行期注入
        }
        PARTIAL_TICK = field;
    }

    private RenderStates() {
    }

    /**
     * 读取渲染状态的插值时间
     */
    public static float partialTick(EntityRenderState state) {
        if (state instanceof com.github.tartaricacid.touhoulittlemaid.geckolib3.core.GeckoRenderStatePartialTick accessor) {
            return accessor.tlm$getPartialTick();
        }
        if (PARTIAL_TICK != null) {
            try {
                return PARTIAL_TICK.getFloat(state);
            } catch (IllegalAccessException ignored) {
                // 回退
            }
        }
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
    }

    /**
     * 写入渲染状态的插值时间，字段不存在时静默忽略
     */
    public static void setPartialTick(EntityRenderState state, float partialTick) {
        if (state instanceof com.github.tartaricacid.touhoulittlemaid.geckolib3.core.GeckoRenderStatePartialTick accessor) {
            accessor.tlm$setPartialTick(partialTick);
            return;
        }
        if (PARTIAL_TICK != null) {
            try {
                PARTIAL_TICK.setFloat(state, partialTick);
            } catch (IllegalAccessException ignored) {
                // 忽略
            }
        }
    }
}
