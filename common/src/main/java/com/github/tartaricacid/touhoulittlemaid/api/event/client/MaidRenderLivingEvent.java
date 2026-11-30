package com.github.tartaricacid.touhoulittlemaid.api.event.client;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * 女仆（以及被替换的实体）渲染前后触发的事件，加载器无关版本。
 */
public abstract class MaidRenderLivingEvent<TState extends LivingEntityRenderState, TRenderer extends LivingEntityRenderer<?, TState, ?>>
        extends MaidEvent {
    private final TState state;
    private final TRenderer renderer;
    private final float partialTick;
    private final PoseStack poseStack;
    private final SubmitNodeCollector submitNodeCollector;

    protected MaidRenderLivingEvent(TState state, TRenderer renderer, float partialTick,
                                    PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        this.state = state;
        this.renderer = renderer;
        this.partialTick = partialTick;
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
    }

    public TState getState() {
        return state;
    }

    public TRenderer getRenderer() {
        return renderer;
    }

    public float getPartialTick() {
        return partialTick;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    /**
     * 渲染前
     */
    public static class Pre<TState extends LivingEntityRenderState, TRenderer extends LivingEntityRenderer<?, TState, ?>>
            extends MaidRenderLivingEvent<TState, TRenderer> {
        public Pre(TState state, TRenderer renderer, float partialTick,
                   PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
            super(state, renderer, partialTick, poseStack, submitNodeCollector);
        }
    }

    /**
     * 渲染后
     */
    public static class Post<TState extends LivingEntityRenderState, TRenderer extends LivingEntityRenderer<?, TState, ?>>
            extends MaidRenderLivingEvent<TState, TRenderer> {
        public Post(TState state, TRenderer renderer, float partialTick,
                    PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
            super(state, renderer, partialTick, poseStack, submitNodeCollector);
        }
    }
}
