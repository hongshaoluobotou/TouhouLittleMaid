package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.gecko.layer;

import com.github.tartaricacid.touhoulittlemaid.api.backpack.MaidBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.gecko.GeckoMaidRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client.TaczGunRenderer;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client.TaczHolster;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.GeoLayerRenderer;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.render.built.GeoLocatorType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import static com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.LOOKUP;

public class GeckoLayerMaidBackItem implements GeoLayerRenderer<EntityMaidRenderState, GeckoMaidRenderData> {
    @Override
    public void submit(SubmitNodeCollector submitNode, PoseStack poseStack, EntityMaidRenderState state,
                       GeckoMaidRenderData data, CameraRenderState camera) {
        if (state.backItem.isEmpty() || state.backpack == null) {
            return;
        }
        if (state.gunHolster != null && state.gunHolster.submitAtLocator(state, data, poseStack, submitNode)) {
            return;
        }
        if (data.modelState.locatorGroupSize(GeoLocatorType.BACKPACK) > 0) {
            data.modelState.visitLocatorGroup(GeoLocatorType.BACKPACK, poseStack,
                    locator -> renderBackItem(submitNode, locator, state));
        } else {
            poseStack.pushPose();
            renderBackItem(submitNode, poseStack, state);
            poseStack.popPose();
        }
    }

    public void renderBackItem(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, EntityMaidRenderState state) {
        assert state.backpack != null;

        Identifier id = state.backpack.getId();
        MaidBackpackRenderData renderData = LOOKUP.apply(id);

        poseStack.translate(0, 1, 0.25);
        poseStack.rotate(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0, 0.5, -0.25);
        renderData.offsetBackpackItem(poseStack);
        if (state.gunHolster != null) {
            TaczHolster.adjustBackItem(poseStack);
            TaczGunRenderer.submit(state, state.backItem, poseStack, submitNodeCollector);
        } else {
            state.backItem.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
