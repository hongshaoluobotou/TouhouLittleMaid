package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 抱着女仆时，将玩家（第三人称）手臂摆成环抱姿势。
 *
 * <p>26.3 起 {@link HumanoidModel#setupAnim} 只接收 {@code RenderState} 而非实体本身，
 * 因此通过 {@link AvatarRenderState#id} 与本地玩家对比定位，再通过世界中的实体
 * 判断首乘者是否为女仆。两端（NeoForge/Fabric）共用此 mixin。
 */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    @Final
    public ModelPart rightArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "TAIL"))
    private void tlm$poseArmsWhileCarryingMaid(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || avatar.id != player.getId()) {
            return;
        }
        Entity firstPassenger = player.getFirstPassenger();
        if (firstPassenger instanceof EntityMaid) {
            this.leftArm.xRot = (float) Math.toRadians(-65);
            this.leftArm.yRot = (float) Math.toRadians(10);
            this.rightArm.xRot = (float) Math.toRadians(-65);
            this.rightArm.yRot = (float) Math.toRadians(-10);
        }
    }
}
