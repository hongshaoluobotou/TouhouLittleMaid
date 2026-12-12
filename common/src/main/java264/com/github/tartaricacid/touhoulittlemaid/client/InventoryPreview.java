package com.github.tartaricacid.touhoulittlemaid.client;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityChairRenderState;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class InventoryPreview {
    private InventoryPreview() {
    }

    // 缓存图标和模型列表会传固定视线坐标，不能直接使用当前鼠标位置。
    public static void extractEntityInInventoryFollowsMouse(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                                            int size, float offsetY, float mouseX, float mouseY, LivingEntity entity) {
        EntityRenderState state = EntityPortraitWidget.extractRenderState(entity);
        float yaw = (float) Math.atan(((x0 + x1) / 2.0F - mouseX) / 40.0F) * 20.0F;
        float pitch = (float) Math.atan(((y0 + y1) / 2.0F - mouseY) / 40.0F) * 20.0F;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180.0F + yaw;
            living.yRot = yaw;
            living.xRot = living.pose == Pose.FALL_FLYING ? 0.0F : -pitch;
        }
        startGeckoUpdate(state);
        Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(pitch));
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        Vector3f translation = new Vector3f(0, state.boundingBoxHeight / 2.0F + offsetY, 0);
        graphics.entity(state, size, translation, rotation, tilt, x0, y0, x1, y1);
    }

    // 格子共用缓存实体，必须在写入视角后、下一个格子切换模型前启动当前状态的动画任务。
    public static void startGeckoUpdate(EntityRenderState state) {
        if (state instanceof EntityMaidRenderState maid && maid.geckoUpdateTask != null) {
            maid.geckoUpdateTask.start();
        } else if (state instanceof EntityChairRenderState chair && chair.geckoUpdateTask != null) {
            chair.geckoUpdateTask.start();
        }
    }
}
