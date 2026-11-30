package com.github.tartaricacid.touhoulittlemaid.compat.patpat;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.client.util.RenderStates;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * PatPat 兼容：摸头时让女仆模型跟随 PatPat 的缩放动画。
 *
 * <p>原版 {@code LivingEntityRenderer} 的渲染路径由 PatPat 自己的 mixin 处理，
 * TLM 只需在自绘分支（GeckoLib / YSM）显式调用。
 *
 * <p>26.3 的渲染拆成 extract / submit 两段，{@code submit} 只拿得到渲染状态，
 * 因此这里通过渲染状态里记录的实体 id 反查实体（与原 1.21 在 render 阶段直接拿实体等价）。
 */
public class PatPatCompat {
    private static final String PATPAT_ID = "patpat";
    private static boolean isLoaded = false;

    public static void init() {
        isLoaded = Platform.get().isModLoaded(PATPAT_ID);
    }

    public static void renderPat(EntityMaidRenderState state, PoseStack poseStack) {
        if (!isLoaded) {
            return;
        }
        LivingEntity entity = findEntity(state.maidEntityId);
        if (entity != null) {
            PatPatRenderer.scaleEntityIfPatted(entity, poseStack, RenderStates.partialTick(state));
        }
    }

    @Nullable
    private static LivingEntity findEntity(int entityId) {
        if (entityId < 0) {
            return null;
        }
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        Entity entity = level.getEntity(entityId);
        return entity instanceof LivingEntity living ? living : null;
    }
}
