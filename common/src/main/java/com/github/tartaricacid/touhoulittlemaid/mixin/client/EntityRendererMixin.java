package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.GeckoRenderStatePartialTick;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 抽取渲染状态时记录部分 tick，供 Gecko 动画插值使用。
 */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void tlm$capturePartialTick(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        if (state instanceof GeckoRenderStatePartialTick accessor) {
            accessor.tlm$setPartialTick(partialTick);
        }
    }
}
