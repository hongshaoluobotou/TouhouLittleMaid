package com.github.tartaricacid.touhoulittlemaid.compat.simplehats;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fonnymunkey.simplehats.common.item.HatItem;
import fonnymunkey.simplehats.common.item.HatItemDyeable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Simple Hats 兼容：女仆装饰栏（头部）物品是 Simple Hats 的帽子时，叠加渲染帽子模型。
 *
 * <p>26.3 的渲染拆成 extract（准备 {@link ItemStackRenderState}）与 submit（提交节点）两段，
 * 因此这里不再直接调用 {@code ItemInHandRenderer#renderItem}。
 *
 * <p>Bedrock 模型与 GeckoLib 模型的头部坐标系不同，分别走 {@link #submitBedrock} 与
 * {@link #submitGecko}（变换系数沿用 1.21 原分支，26.3 官方 HatLayer 的系数为 0.625，此处保持原值）。
 */
public class SimpleHatsCompat {
    private static final String SIMPLE_HATS = "simplehats";
    private static boolean isLoaded = false;

    public static void init() {
        isLoaded = Platform.get().isModLoaded(SIMPLE_HATS);
    }

    public static boolean isHatItem(ItemStack stack) {
        return isLoaded && !stack.isEmpty() && HatItemCheck.isHat(stack);
    }

    public static void extract(ItemStackRenderState state, ItemStack stack, LivingEntity entity) {
        if (!isLoaded) {
            return;
        }
        Minecraft.getInstance().getItemModelResolver()
                .updateForLiving(state, stack, ItemDisplayContext.HEAD, entity);
    }

    /**
     * Bedrock 模型：调用方需先把 pose 定位到头部（{@code getHead().translateAndRotate}）。
     */
    public static void submitBedrock(ItemStackRenderState state, PoseStack poseStack,
                                     SubmitNodeCollector submitNodeCollector, int light, int outlineColor) {
        if (!isLoaded) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, -0.25F, 0.0F);
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.63F, -0.63F, -0.63F);
        state.submit(poseStack, submitNodeCollector, light, OverlayTexture.NO_OVERLAY, outlineColor);
        poseStack.popPose();
    }

    /**
     * GeckoLib 模型：locator 已定位到头部骨骼。
     */
    public static void submitGecko(ItemStackRenderState state, PoseStack poseStack,
                                   SubmitNodeCollector submitNodeCollector, int light, int outlineColor) {
        if (!isLoaded) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0, 0.25, 0);
        poseStack.scale(0.71F, 0.71F, 0.71F);
        state.submit(poseStack, submitNodeCollector, light, OverlayTexture.NO_OVERLAY, outlineColor);
        poseStack.popPose();
    }

    /**
     * 单独持有 Simple Hats 的类型引用，保证未安装该 mod 时不会触达其类。
     */
    private static final class HatItemCheck {
        private static boolean isHat(ItemStack stack) {
            return stack.getItem() instanceof HatItem || stack.getItem() instanceof HatItemDyeable;
        }
    }
}
