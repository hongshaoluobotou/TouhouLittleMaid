package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.compat.carryon.client.CarryOnMaidRenderContext;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import tschipp.carryon.common.carry.CarryOnData;

@Pseudo
@Mixin(targets = "tschipp.carryon.client.render.CarriedObjectRender", remap = false)
public abstract class CarryOnMaidRenderMixin {
    @WrapOperation(method = "drawEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
    private static EntityRenderState tlm$extractCarriedMaid(EntityRenderDispatcher dispatcher, Entity entity,
                                                           float partialTick, Operation<EntityRenderState> original,
                                                           @Local(argsOnly = true) Player player) {
        if (entity instanceof EntityMaid maid) {
            // Carry On 缓存的渲染实体不参与世界 tick，借搬运者的时钟推进 Gecko 动画过渡。
            maid.tickCount = player.tickCount;
            return ScopedValue.where(CarryOnMaidRenderContext.CURRENT, new CarryOnMaidRenderContext(maid, player))
                    .call(() -> original.call(dispatcher, entity, partialTick));
        }
        return original.call(dispatcher, entity, partialTick);
    }

    @WrapOperation(method = "drawEntity", at = @At(value = "INVOKE",
            target = "Ltschipp/carryon/client/render/CarryRenderHelper;setupEntityTransformations(Lnet/minecraft/world/entity/player/Player;Lcom/mojang/blaze3d/vertex/PoseStack;Ltschipp/carryon/common/carry/CarryOnData;Z)V"))
    private static void tlm$positionCarriedMaid(Player player, PoseStack pose, CarryOnData carry, boolean firstPerson,
                                               Operation<Void> original, @Local Entity entity) {
        if (!(entity instanceof EntityMaid)) {
            original.call(player, pose, carry, firstPerson);
            return;
        }

        // TODO: 后续可将两种视角的坐标变换迁到 compat/carryon/client，迁移时需保持第三人称矩阵栈平衡。
        if (firstPerson) {
            // 公主抱动画自带横向旋转和抬升，按相机坐标定位，避免普通搬运的身高偏移和侧转。
            pose.translate(0, -1.1, -1.05);
            pose.rotate(Axis.YP.rotationDegrees(180));
            pose.scale(0.8f, 0.8f, 0.8f);
            return;
        }

        // Carry On 在第三人称会额外弹出一层。撤销玩家模型的坐标变换后使用 TLM 的乘坐偏移。
        pose.pushPose();
        pose.translate(0, 1.501, 0);
        pose.scale(-1, -1, 1);
        pose.translate(0, player.isDescending() ? -0.15 : 0.15, -0.75);
        pose.rotate(Axis.YP.rotationDegrees(180));
    }
}
