package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 女仆不踩坏耕地。
 *
 * <p>对应 NeoForge 端的 {@code BlockEvent.FarmlandTrampleEvent} 监听（见
 * {@code event/maid/MaidFarmlandTrample}）。Fabric 端没有等价事件，只能在
 * {@link FarmlandBlock#turnToBaseBlock} 入口拦截，这样仍会正常执行 {@code super.fallOn} 的摔落伤害。
 */
@Mixin(FarmlandBlock.class)
public class FarmlandTrampleMixin {
    @Inject(method = "turnToBaseBlock", at = @At("HEAD"), cancellable = true)
    private void tlm$preventMaidTrample(Entity sourceEntity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (sourceEntity instanceof EntityMaid) {
            ci.cancel();
        }
    }
}
