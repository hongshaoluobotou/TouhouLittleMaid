package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.api.mixin.IPlayerMixin;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin implements IPlayerMixin {
    @Unique
    private long removeVehicleTimestamp = -1L;

    @Inject(method = "removeVehicle()V", at = @At("HEAD"))
    private void tlmRemoveVehicle(CallbackInfo ci) {
        removeVehicleTimestamp = Util.getMillis();
    }

    @Override
    public boolean tlmInRemoveVehicleCooldown() {
        // 三秒冷却时间
        return Util.getMillis() - removeVehicleTimestamp < 3000;
    }

    @Inject(method = "wantsToStopRiding()Z", at = @At("HEAD"), cancellable = true)
    private void tlmWantsToStopRiding(CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        // 飞行中的扫帚：保留 Shift 作为下降控制，禁止潜行下车（避免空中误触坠落）
        // 落地后（onGround）则放行潜行下车，符合原版骑乘直觉，消除“下不来”困境
        if (player.isShiftKeyDown() && player.getVehicle() instanceof EntityBroom broom && !broom.onGround()) {
            cir.setReturnValue(false);
        }
    }
}
