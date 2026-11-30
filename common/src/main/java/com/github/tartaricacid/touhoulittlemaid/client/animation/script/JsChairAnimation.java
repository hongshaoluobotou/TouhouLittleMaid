package com.github.tartaricacid.touhoulittlemaid.client.animation.script;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.animation.IAnimation;
import com.github.tartaricacid.touhoulittlemaid.client.animation.CustomJsAnimationManger;
import static com.github.tartaricacid.touhoulittlemaid.api.animation.IAnimation.root;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityChairRenderState;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import javax.script.Invocable;
import java.util.HashMap;

/**
 * 椅子 JS 动画适配器。与 {@link JsMaidAnimation} 对称。
 */
public final class JsChairAnimation implements IAnimation<EntityChairRenderState> {
    private final Object scriptObject;
    private final EntityChairWrapper wrapper = new EntityChairWrapper();

    public JsChairAnimation(Object scriptObject) {
        this.scriptObject = scriptObject;
    }

    @Override
    public void setupAnimation(EntityChairRenderState state, HashMap<String, BedrockPart> models) {
        Invocable invocable = (Invocable) CustomJsAnimationManger.NASHORN;
        EntityChair chair = resolveChair(state);
        if (chair == null) {
            return;
        }
        HashMap<String, ModelRendererWrapper> wrapped = Maps.newHashMap();
        models.forEach((name, part) -> wrapped.put(name, new ModelRendererWrapper(part)));

        GlWrapper.setRoot(root(models));
        try {
            wrapper.setData(chair);
            invocable.invokeMethod(scriptObject, "animation",
                    wrapper,
                    state.walkAnimationPos,
                    state.walkAnimationSpeed,
                    state.ageInTicks,
                    state.yRot,
                    state.xRot,
                    0.0625f,
                    wrapped);
        } catch (Exception e) {
            TouhouLittleMaid.LOGGER.error("Failed to apply JS chair animation", e);
            if (state.chairInfo != null) {
                CustomPackLoader.CHAIR_MODELS.removeAnimation(state.chairInfo.getModelId().toString());
            }
        } finally {
            wrapper.clearData();
            GlWrapper.clearRoot();
        }
    }

    private static EntityChair resolveChair(EntityChairRenderState state) {
        if (state.chairEntityId < 0 || Minecraft.getInstance().level == null) {
            return null;
        }
        Entity entity = Minecraft.getInstance().level.getEntity(state.chairEntityId);
        return entity instanceof EntityChair chair ? chair : null;
    }
}
