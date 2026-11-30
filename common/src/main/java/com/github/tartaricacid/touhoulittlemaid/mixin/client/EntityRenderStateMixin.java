package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.GeckoRenderStatePartialTick;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 为渲染状态补充部分 tick 字段（原版该类没有该字段）。
 */
@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements GeckoRenderStatePartialTick {
    @Unique
    private float tlm$partialTick = 1.0F;

    @Override
    public float tlm$getPartialTick() {
        return this.tlm$partialTick;
    }

    @Override
    public void tlm$setPartialTick(float partialTick) {
        this.tlm$partialTick = partialTick;
    }
}
