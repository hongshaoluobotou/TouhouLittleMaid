package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczApi;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

import javax.annotation.Nullable;
import java.lang.invoke.VarHandle;

/** 女仆自绘层不经过原版 ItemInHandLayer，提交期间需像 TaCZ 一样区分主手和副手。 */
public final class TaczGunRenderer {
    private static final VarHandle FLASH = findFlag(TaczApi.MUZZLE_FLASH);
    private static final VarHandle SHELL = findFlag(TaczApi.SHELL);
    private static final VarHandle MAIN_HAND = findFlag(TaczApi.MAIN_HAND_SUBMIT);

    private TaczGunRenderer() {
    }

    @Nullable
    private static VarHandle findFlag(TaczApi.Member member) {
        try {
            VarHandle field = member.findVariable();
            return field.isAccessModeSupported(VarHandle.AccessMode.SET) ? field : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // Modrinth 0.8.6 缺少主手标记，各字段独立降级。
            return null;
        }
    }

    private static boolean setFlag(@Nullable VarHandle field, boolean value) {
        if (field == null) {
            return false;
        }
        boolean previous = (boolean) field.get();
        field.set(value);
        return previous;
    }

    /**
     * 临时设置 TaCZ 的渲染标记，避免自绘女仆借用玩家的特效状态。
     * 提交完成或抛出异常时都恢复原值，防止影响随后提交的玩家、副手或背部物品。
     */
    public static void submit(EntityMaidRenderState state, ItemStackRenderState item, PoseStack pose,
                              SubmitNodeCollector collector) {
        boolean flash = setFlag(FLASH, false);
        boolean shell = setFlag(SHELL, false);
        boolean mainHand = setFlag(MAIN_HAND, item == state.getMainHandItemState());
        try {
            item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        } finally {
            setFlag(FLASH, flash);
            setFlag(SHELL, shell);
            setFlag(MAIN_HAND, mainHand);
        }
    }
}
