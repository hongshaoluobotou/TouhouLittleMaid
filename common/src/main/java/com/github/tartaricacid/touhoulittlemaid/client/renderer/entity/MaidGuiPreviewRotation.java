package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

/**
 * GUI 实体预览中把 render state 的朝向同步到女仆实体字段的公共逻辑。
 *
 * <p>26.3 的原版实体预览只把朝向写进 {@code LivingEntityRenderState}；而 OpenYSM 计算
 * {@code EntityModelData} 时读的是实体自身的 {@code yBodyRot}/{@code yHeadRot}/{@code xRot}。
 * 因此 PiP 渲染窗口内需要临时同步这些字段，渲染结束后恢复，避免影响世界渲染与网络同步。
 */
public final class MaidGuiPreviewRotation {
    private MaidGuiPreviewRotation() {
    }

    /**
     * 保存实体的朝向字段。数组顺序：yRot、yBodyRot、yBodyRotO、yHeadRot、yHeadRotO、xRot、xRotO。
     */
    public static float[] save(EntityMaid maid) {
        return new float[]{
                maid.getYRot(), maid.yBodyRot, maid.yBodyRotO,
                maid.yHeadRot, maid.yHeadRotO, maid.getXRot(), maid.xRotO
        };
    }

    /**
     * 把预览用的 render state 朝向写进实体字段。
     *
     * <p>{@code state.yRot} 是「头部相对身体的偏角」，而 OpenYSM 的 {@code netHeadYaw} 取的是
     * {@code -(headRot - bodyRot)}；加上 YSM 骨骼坐标系与普通模型镜像，头部绝对朝向要取
     * {@code bodyRot + yRot}，视觉方向才与普通模型一致。
     */
    public static void apply(EntityMaid maid, EntityMaidRenderState state) {
        maid.setYRot(state.yRot);
        maid.yBodyRot = state.bodyRot;
        maid.yBodyRotO = state.bodyRot;
        maid.yHeadRot = state.bodyRot + state.yRot;
        maid.yHeadRotO = state.bodyRot + state.yRot;
        maid.setXRot(state.xRot);
        maid.xRotO = state.xRot;
    }

    public static void restore(EntityMaid maid, float[] old) {
        maid.setYRot(old[0]);
        maid.yBodyRot = old[1];
        maid.yBodyRotO = old[2];
        maid.yHeadRot = old[3];
        maid.yHeadRotO = old[4];
        maid.setXRot(old[5]);
        maid.xRotO = old[6];
    }
}
