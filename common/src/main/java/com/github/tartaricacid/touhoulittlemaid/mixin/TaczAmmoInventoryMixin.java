package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczAmmoInventory;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 用字符串指定可选目标，以 Object[] 接收 TaCZ 的 LazyOptional[]，避免编译期引用其类型。 */
@Pseudo
@Mixin(targets = "cn.sh1rocu.tacz.util.itemhandler.entity.EntityEquipmentInvWrapper", remap = false)
public abstract class TaczAmmoInventoryMixin {
    @Inject(method = "create(Lnet/minecraft/world/entity/LivingEntity;)[Lcn/sh1rocu/tacz/util/forge/LazyOptional;",
            at = @At("RETURN"), require = 0)
    private static void tlm$includeMaidAmmo(LivingEntity entity, CallbackInfoReturnable<Object[]> callback) {
        if (entity instanceof EntityMaid maid) {
            TaczAmmoInventory.includeBackpack(maid, callback.getReturnValue());
        }
    }
}
