package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task;

import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ProjectileWeaponItem;

import java.util.function.ToIntFunction;

public class MaidAttackStrafingTask extends Behavior<EntityMaid> {
    private final StrafeProfile profile;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    /** 走位距离为负表示主手武器不匹配。弓弩用武器射程，枪械用女仆的工作半径。 */
    private record StrafeProfile(ToIntFunction<EntityMaid> range, double retreatRatio, double advanceRatio,
                                 float forwardSpeed, float sidewaysSpeed) {
        static final StrafeProfile PROJECTILE = new StrafeProfile(
                maid -> maid.getMainHandItem().getItem() instanceof ProjectileWeaponItem weapon
                        ? weapon.getDefaultProjectileRange() : -1, 0.2, 0.5, 0.5F, 0.5F);
        static final StrafeProfile GUN = new StrafeProfile(
                maid -> TaczCompat.isGun(maid.getMainHandItem()) ? maid.getHomeRadius() : -1,
                0.6, 0.65, 0.4F, 0.2F);
    }

    public MaidAttackStrafingTask() {
        this(StrafeProfile.PROJECTILE);
    }

    public static MaidAttackStrafingTask forGun() {
        return new MaidAttackStrafingTask(StrafeProfile.GUN);
    }

    private MaidAttackStrafingTask(StrafeProfile profile) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                        MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED,
                        MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT,
                        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT),
                1200);
        this.profile = profile;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel worldIn, EntityMaid owner) {
        return profile.range.applyAsInt(owner) >= 0 &&
               owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                       .filter(Entity::isAlive)
                       .isPresent();
    }

    @Override
    protected void tick(ServerLevel worldIn, EntityMaid owner, long gameTime) {
        int maxAttackDistance = profile.range.applyAsInt(owner);
        if (maxAttackDistance < 0) {
            return;
        }
        owner.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent((target) -> {
            double distance = owner.distanceTo(target);

            if (distance < owner.searchRadius()) {
                ++this.strafingTime;
            } else {
                this.strafingTime = -1;
            }

            // 如果攻击时间也足够长，随机对走位方向和前后走位进行反转
            if (this.strafingTime >= 20) {
                if (owner.getRandom().nextFloat() < 0.3) {
                    this.strafingClockwise = !this.strafingClockwise;
                }
                if (owner.getRandom().nextFloat() < 0.3) {
                    this.strafingBackwards = !this.strafingBackwards;
                }
                this.strafingTime = 0;
            }

            // 如果攻击时间大于 -1
            if (this.strafingTime > -1) {
                // 依据距离远近决定是否前后走位
                if (distance > maxAttackDistance * profile.advanceRatio) {
                    this.strafingBackwards = false;
                } else if (distance < maxAttackDistance * profile.retreatRatio) {
                    this.strafingBackwards = true;
                }

                // 应用走位，但需要考虑玩家位置
                if (!owner.hasHome() && owner.getOwner() instanceof Player player && owner.distanceTo(player) >= owner.getHomeRadius()) {
                    owner.stopInPlace();
                } else {
                    owner.getMoveControl().strafe(this.strafingBackwards ? -profile.forwardSpeed : profile.forwardSpeed,
                            this.strafingClockwise ? profile.sidewaysSpeed : -profile.sidewaysSpeed);
                }
                owner.setYRot(Mth.rotateIfNecessary(owner.getYRot(), owner.yHeadRot, 0.0F));
                BehaviorUtils.lookAtEntity(owner, target);
            } else {
                // 否则只朝向攻击目标
                BehaviorUtils.lookAtEntity(owner, target);
            }
        });
    }

    @Override
    protected void start(ServerLevel worldIn, EntityMaid entityIn, long gameTimeIn) {
        entityIn.setSwingingArms(true);
    }

    @Override
    protected void stop(ServerLevel worldIn, EntityMaid entityIn, long gameTimeIn) {
        entityIn.setSwingingArms(false);
        entityIn.getMoveControl().strafe(0, 0);
    }

    @Override
    protected boolean canStillUse(ServerLevel worldIn, EntityMaid entityIn, long gameTimeIn) {
        return this.checkExtraStartConditions(worldIn, entityIn);
    }
}
