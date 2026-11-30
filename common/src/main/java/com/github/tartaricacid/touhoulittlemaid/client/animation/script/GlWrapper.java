package com.github.tartaricacid.touhoulittlemaid.client.animation.script;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;

/**
 * 脚本侧的变换辅助类。上游直接操作 {@code PoseStack}；26.3 的 submit 是延迟提交的，
 * 动画执行阶段拿不到有效 poseStack，因此改为对模型根节点做整体位移/旋转/缩放。
 */
public final class GlWrapper {
    private static BedrockPart root;

    public static void setRoot(BedrockPart rootIn) {
        root = rootIn;
    }

    public static void clearRoot() {
        root = null;
    }

    public static void translate(double x, double y, double z) {
        if (root != null) {
            root.offsetX += (float) x;
            root.offsetY += (float) y;
            root.offsetZ += (float) z;
        }
    }

    public static void rotate(double angle, double x, double y, double z) {
        if (root == null) {
            return;
        }
        float a = (float) angle;
        if (normalize(x) != 0) {
            root.xRot += a;
        }
        if (normalize(y) != 0) {
            root.yRot += a;
        }
        if (normalize(z) != 0) {
            root.zRot += a;
        }
    }

    public static void scale(double x, double y, double z) {
        if (root != null) {
            root.xScale *= (float) x;
            root.yScale *= (float) y;
            root.zScale *= (float) z;
        }
    }

    public static void pushMatrix() {
        // 延迟提交模型无法提供矩阵栈快照，留空保证旧脚本不报错。
    }

    public static void popMatrix() {
        // 与 pushMatrix 对称。
    }

    private static float normalize(double value) {
        if (value >= 1.0E-5) {
            return 1.0f;
        } else if (value <= -1.0E-5) {
            return -1.0f;
        }
        return 0;
    }
}
