package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.layer;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.api.backpack.MaidBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.model.bedrock.EntityMaidModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.Map;
import java.util.HashMap;

import static com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.LOOKUP;

public class LayerMaidBackpack extends RenderLayer<EntityMaidRenderState, EntityMaidModel> {
    // 背包纹理（Identifier）稳定，按纹理缓存 RenderType，避免每帧 submit 重复建对象
    private static final Map<Identifier, RenderType> RENDER_TYPE_CACHE = new HashMap<>();

    public LayerMaidBackpack(EntityMaidRenderer renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNode, int light, EntityMaidRenderState state, float yRot, float xRot) {
        if (!state.showBackpack || state.backpack == null || !state.modelInfo.isShowBackpack()) {
            return;
        }

        poseStack.pushPose();
        EntityMaidModel parentModel = this.getParentModel();

        // 依据 root 模型的位移对整体进行物品进行偏移、旋转和缩放
        if (parentModel.root() instanceof BedrockPart part) {
            part.translateAndRotate(poseStack);
        }

        // 稍微缩放，避免整数倍的 z-flight
        poseStack.scale(1.01f, 1.01f, 1.01f);
        if (parentModel.hasBackpackPositioningModel()) {
            BedrockPart renderer = parentModel.getBackpackPositioningModel();
            poseStack.translate(renderer.x * 0.0625, 0.0625 * (renderer.y - 23 + 8), 0.0625 * (renderer.z + 4));
        } else {
            poseStack.translate(0, -0.5, 0.25);
        }

        Identifier id = state.backpack.getId();
        MaidBackpackRenderData data = LOOKUP.apply(id);
        var backpackModel = data.getBackpackModel();
        var backpackTexture = data.getBackpackTexture();
        if (backpackModel != null && backpackTexture != null) {
            submitNode.submitModel(
                    backpackModel, state, poseStack, renderType(backpackTexture),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor
            );
        }
        poseStack.popPose();
    }

    private static RenderType renderType(Identifier texture) {
        return RENDER_TYPE_CACHE.computeIfAbsent(texture, RenderTypes::entityCutout);
    }
}
