package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.event.CarryMaidHideArmEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 抱着女仆时隐藏第一人称手臂。这是双端唯一的实现来源（NeoForge 的 {@code RenderHandEvent} 接线已移除，避免重复）。
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void tlm$hideHandsWhileCarryingMaid(float partialTick, PoseStack poseStack, SubmitNodeCollector collector,
                                                PlayerRenderState playerState,
                                                FirstPersonHandsAndItemsRenderState handsState, CallbackInfo ci) {
        if (CarryMaidHideArmEvent.shouldHideHands()) {
            ci.cancel();
        }
    }
}
