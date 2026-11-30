package com.github.tartaricacid.touhoulittlemaid.client.animation.special;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.api.animation.IAnimation;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;

import java.util.HashMap;

public class TridentAnimation implements IAnimation<EntityMaidRenderState> {
    @Override
    public void setupAnimation(EntityMaidRenderState state, HashMap<String, BedrockPart> models) {
        if (!state.sleeping && state.isUsingItem
            && state.useItemHand == InteractionHand.MAIN_HAND
            && state.getMainHandItemStack().is(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tridents")))
        ) {
            BedrockPart armRight = models.get("armRight");
            if (armRight != null) {
                float rot = state.ticksUsingItem / 10f;
                armRight.xRot = (armRight.getInitRotX() - 80) - Math.min(rot, Mth.PI / 2) - 10;
                armRight.zRot = -Math.min(rot, Mth.PI / 6);
            }
        }
    }
}
