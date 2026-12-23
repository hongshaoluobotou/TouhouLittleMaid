package com.github.tartaricacid.touhoulittlemaid.client.entity;

import com.github.tartaricacid.touhoulittlemaid.compat.immersivemelodies.client.ImmersiveMelodiesCompat;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.EntityStateTracker;
import net.minecraft.world.entity.LivingEntity;

public class GeckoMaidStateTracker<T extends LivingEntity> extends EntityStateTracker<T> {
    private ImmersiveMelodiesCompat.ImmersiveMelodiesData imData = new ImmersiveMelodiesCompat.ImmersiveMelodiesData();

    private long previousShotCooldown;

    public GeckoMaidStateTracker(T entity) {
        super(entity);
    }

    @Override
    public void reset() {
        super.reset();
        previousShotCooldown = 0;
    }

    /** 全自动射击可能在上一发冷却归零前同步下一发。 */
    public boolean updateShotCooldown(long cooldown) {
        boolean newShot = cooldown > previousShotCooldown;
        previousShotCooldown = cooldown;
        return newShot;
    }

    @Override
    protected void updateRenderTickData(float currentRenderTick, float lastRenderTick, float partialTicks) {
        super.updateRenderTickData(currentRenderTick, lastRenderTick, partialTicks);
        ImmersiveMelodiesCompat.updateMelodyProgress(this.entity, imData, partialTicks);
    }

    public ImmersiveMelodiesCompat.ImmersiveMelodiesData getImmersiveMelodiesData() {
        return imData;
    }
}
