package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Pose;

import javax.annotation.Nullable;

/** 在提取阶段读取 TaCZ 同步数据，异步 Gecko 动画只使用本帧快照。 */
public record TaczGunPose(TaczCompat.GunState gun, boolean crawling, boolean sprinting) {
    private static final Identifier MINIGUN = Identifier.parse("tacz:minigun");

    @Nullable
    public static TaczGunPose extract(EntityMaid maid) {
        var gun = TaczCompat.readGunState(maid);
        if (gun == null) {
            return null;
        }
        return new TaczGunPose(gun, !maid.isSwimming() && maid.getPose() == Pose.SWIMMING,
                maid.onGround() && maid.isSprinting());
    }

    /**
     * 按爬行、换弹、瞄准、奔跑和普通持枪的顺序选择动画动作。
     * 使用动作名保留枪械专用动画覆盖，后续再根据枪种补齐默认动画名。
     */
    public String selectHoldAnimation(float limbSwingAmount) {
        if (crawling) {
            if (Math.abs(limbSwingAmount) > 0.05) {
                return "tac:climb";
            }
            return gun.firing() ? "tac:climbing:fire" : "tac:climbing";
        }
        if (gun.reloading()) {
            return "tac:reload";
        }
        if (gun.aiming()) {
            return gun.firing() ? "tac:aim:fire" : "tac:aim";
        }
        if (sprinting) {
            return "tac:run";
        }
        return gun.firing() ? "tac:hold:fire" : "tac:hold";
    }

    public void poseArms(@Nullable BedrockPart left, @Nullable BedrockPart right) {
        boolean minigun = MINIGUN.equals(gun.id());
        if (left != null) {
            left.xRot = minigun ? -1.45f : -1.75f;
            left.yRot = minigun ? 1f : 0.5f;
        }
        if (right != null) {
            right.xRot = minigun ? 0.75f : -1.65f;
            right.yRot = minigun ? 0 : -0.174f;
        }
    }

    public void adjustHeldItem(PoseStack pose) {
        pose.translate(0, -0.125, 0);
        if (MINIGUN.equals(gun.id())) {
            pose.rotate(Axis.ZP.rotationDegrees(20));
            pose.rotate(Axis.XP.rotationDegrees(50));
        }
    }
}
