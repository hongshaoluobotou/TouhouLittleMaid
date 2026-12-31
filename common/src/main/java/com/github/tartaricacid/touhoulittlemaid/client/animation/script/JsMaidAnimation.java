package com.github.tartaricacid.touhoulittlemaid.client.animation.script;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart;
import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.animation.IAnimation;
import static com.github.tartaricacid.touhoulittlemaid.api.animation.IAnimation.root;
import com.github.tartaricacid.touhoulittlemaid.client.animation.CustomJsAnimationManger;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import javax.script.Invocable;
import java.util.HashMap;
import java.util.Optional;

/**
 * 把上游 JS 动画脚本对象包装成 26.3 的 {@code IAnimation<EntityMaidRenderState>}。
 *
 * <p>常规渲染通过 {@code maidEntityId} 反查。Carry On 搬运时使用未加入客户端世界的渲染实体。
 */
public final class JsMaidAnimation implements IAnimation<EntityMaidRenderState> {
    private final Object scriptObject;
    private final EntityMaidWrapper wrapper = new EntityMaidWrapper();

    public JsMaidAnimation(Object scriptObject) {
        this.scriptObject = scriptObject;
    }

    @Override
    public void setupAnimation(EntityMaidRenderState state, HashMap<String, BedrockPart> models) {
        Invocable invocable = (Invocable) CustomJsAnimationManger.NASHORN;
        EntityMaid maid = resolveMaid(state);
        if (maid == null) {
            return;
        }

        // 脚本拿到的是 IModelRenderer 包装；每次动画重新绑定，避免跨模型复用。
        HashMap<String, ModelRendererWrapper> wrapped = Maps.newHashMap();
        models.forEach((name, part) -> wrapped.put(name, new ModelRendererWrapper(part)));

        BedrockPart root = root(models);
        GlWrapper.setRoot(root);
        try {
            wrapper.setData(maid, state.swingTime, state.playerVehicle);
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
            TouhouLittleMaid.LOGGER.error("Failed to apply JS maid animation for model {}", state.modelId, e);
            if (state.modelId != null) {
                CustomPackLoader.MAID_MODELS.removeAnimation(state.modelId);
            }
        } finally {
            wrapper.clearData();
            GlWrapper.clearRoot();
        }
    }

    private static EntityMaid resolveMaid(EntityMaidRenderState state) {
        if (state.carryOn != null) {
            return state.carryOn.maid();
        }
        if (state.maidEntityId < 0 || Minecraft.getInstance().level == null) {
            return null;
        }
        Entity entity = Minecraft.getInstance().level.getEntity(state.maidEntityId);
        return entity instanceof EntityMaid maid ? maid : null;
    }

    @SuppressWarnings("unused")
    private static Optional<EntityMaid> optionalMaid(EntityMaidRenderState state) {
        return Optional.ofNullable(resolveMaid(state));
    }
}
