package com.github.tartaricacid.touhoulittlemaid.compat.carryon.client;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Carry On 提取女仆渲染状态期间绑定的搬运上下文。
 * {@link #currentFor} 按实体实例匹配，避免嵌套渲染时其他女仆误用同一搬运者。
 * 提取结束后绑定自动解除，异步动画从 {@code EntityMaidRenderState.carryOn} 读取已捕获的上下文。
 */
public record CarryOnMaidRenderContext(EntityMaid maid, Player carrier) {
    public static final ScopedValue<CarryOnMaidRenderContext> CURRENT = ScopedValue.newInstance();

    @Nullable
    public static CarryOnMaidRenderContext currentFor(EntityMaid maid) {
        CarryOnMaidRenderContext render = CURRENT.isBound() ? CURRENT.get() : null;
        return render != null && render.maid() == maid ? render : null;
    }
}
