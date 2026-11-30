package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.gecko.layer;

import com.github.tartaricacid.touhoulittlemaid.api.backpack.MaidBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.gecko.GeckoMaidRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.GeoLayerRenderer;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.render.built.GeoLocatorType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

import static com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.LOOKUP;

public class GeckoLayerMaidBackpack implements GeoLayerRenderer<EntityMaidRenderState, GeckoMaidRenderData> {
    // 背包纹理（Identifier）稳定，按纹理缓存 RenderType，避免每帧 submit 重复建对象
    private static final Map<Identifier, RenderType> RENDER_TYPE_CACHE = new HashMap<>();

    @Override
    public void submit(SubmitNodeCollector submitNode, PoseStack poseStack, EntityMaidRenderState state, GeckoMaidRenderData data, CameraRenderState camera) {
        if (state.backpack == null || !state.showBackpack) {
            return;
        }
        data.modelState.visitLocatorGroup(GeoLocatorType.BACKPACK, poseStack, locator -> {
            locator.translate(0, 1, 0.25);
            locator.rotate(Axis.ZP.rotationDegrees(180));

            Identifier id = state.backpack.getId();
            MaidBackpackRenderData renderData = LOOKUP.apply(id);
            var backpackModel = renderData.getBackpackModel();
            var backpackTexture = renderData.getBackpackTexture();
            if (backpackModel != null && backpackTexture != null) {
                submitNode.submitModel(
                        backpackModel, state, poseStack, RENDER_TYPE_CACHE.computeIfAbsent(backpackTexture, RenderTypes::entityCutout),
                        state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor
                );
            }
        });
    }
}