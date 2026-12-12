package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidDamagePipeline;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric 端没有 LivingDamageEvent 这类“扣血前修改伤害”的事件，故在 vanilla
 * {@link LivingEntity#getDamageAfterMagicAbsorb(DamageSource, float)} 返回处注入女仆的自定义减伤。
 *
 * <p>该方法是原版 {@code actuallyHurt} 中“护甲/魔抗之后、吸收之心之前”的唯一调用点，
 * 因此在此注入可让护甲/魔抗/吸收/扣血全部继续由原版完成，与 NeoForge 端经
 * {@code LivingDamageEvent.Pre} 注入的行为对齐。
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void tlm$applyMaidModReductions(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (((Object) this) instanceof EntityMaid maid) {
            cir.setReturnValue(MaidDamagePipeline.applyModDamageReductions(maid, source, cir.getReturnValue()));
        }
    }
}
