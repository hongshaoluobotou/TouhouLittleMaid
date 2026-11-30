package com.github.tartaricacid.touhoulittlemaid.compat.patpat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lopymine.patpat.client.render.PatPatClientRenderer;
import net.minecraft.world.entity.LivingEntity;

/**
 * 隔离 PatPat 类型引用：只有 {@link PatPatCompat} 确认 mod 加载后才会被触达。
 */
public class PatPatRenderer {
    static void scaleEntityIfPatted(LivingEntity livingEntity, PoseStack matrixStack, float tickDelta) {
        PatPatClientRenderer.scaleEntityIfPatted(livingEntity, matrixStack, tickDelta);
    }
}
