package com.github.tartaricacid.touhoulittlemaid.event.maid;

import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class SwitchSittingEvent {
    public static void onInteractMaid(InteractMaidEvent event) {
        Player player = event.getPlayer();
        EntityMaid maid = event.getMaid();
        Level world = event.getWorld();

        if (player.isShiftKeyDown() && !player.getMainHandItem().is(InitItems.KAPPA_COMPASS.get())) {
            // Carry On 在服务端先尝试抱起。双手空闲时不在客户端抢先切换坐姿，
            // 搬运键改绑或禁止搬运时，服务端仍会走到这里并同步坐姿。
            if (world.isClientSide() && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
                    && Platform.get().isModLoaded(CompatMods.CARRY_ON)) {
                event.setCanceled(true);
                return;
            }
            maid.setInSittingPose(!maid.isMaidInSittingPose());
            if (maid.isMaidInSittingPose()) {
                maid.getNavigation().stop();
                maid.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                maid.setTarget(null);
            }
            if (maid.hasHome() && maid.canBrainMoving()) {
                maid.getSchedulePos().restrictTo(maid);
                BehaviorUtils.setWalkAndLookTargetMemories(maid, maid.getHomePosition(), 0.7f, 3);
            }
            maid.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                    ((world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            event.setCanceled(true);
        }
    }
}
