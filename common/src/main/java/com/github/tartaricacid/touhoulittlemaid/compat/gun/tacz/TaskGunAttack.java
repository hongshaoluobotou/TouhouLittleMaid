package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.api.task.IRangedAttackTask;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidAttackStrafingTask;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidRangedWalkToTarget;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidUseShieldTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.init.InitSounds;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.util.SoundUtil;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** 枪械任务负责索敌、脱战和走位，具体射击动作由 {@link GunShootTargetTask} 驱动。 */
final class TaskGunAttack implements IRangedAttackTask {
    private static final Identifier UID = IdentifierUtil.modLoc("gun_attack");

    private final TaczGunAccess guns;

    TaskGunAttack(TaczGunAccess guns) {
        this.guns = guns;
    }

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public ItemStack getIcon() {
        return InitItems.TACZ_GUN_ICON.get().getDefaultInstance();
    }

    @Override
    public SoundEvent getAmbientSound(EntityMaid maid) {
        return SoundUtil.attackSound(maid, InitSounds.MAID_RANGE_ATTACK.get(), 0.5f);
    }

    @Override
    public boolean enableLookAndRandomWalk(EntityMaid maid) {
        return false;
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> createBrainTasks(EntityMaid maid) {
        return createAttackBehaviors(maid, false);
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> createRideBrainTasks(EntityMaid maid) {
        return createAttackBehaviors(maid, true);
    }

    /**
     * 地面和骑乘共用索敌、脱战与射击行为。只有地面才安排追击、走位和举盾，
     * 避免骑乘时行为试图控制女仆移动。脱战距离随当前主手枪种变化。
     */
    private List<Pair<Integer, BehaviorControl<? super EntityMaid>>> createAttackBehaviors(EntityMaid maid, boolean riding) {
        List<Pair<Integer, BehaviorControl<? super EntityMaid>>> tasks = new ArrayList<>();
        BehaviorControl<EntityMaid> start = StartAttacking.create(
                (_, shooter) -> holdsGun(shooter), (_, shooter) -> IRangedAttackTask.findFirstValidAttackTarget(shooter));
        BehaviorControl<EntityMaid> stop = StopAttackingIfTargetInvalid.create(
                (_, target) -> !holdsGun(maid) || maid.distanceTo(target) > searchRadius(maid));
        tasks.add(Pair.of(5, start));
        tasks.add(Pair.of(5, stop));
        if (!riding) {
            tasks.add(Pair.of(5, MaidRangedWalkToTarget.create(0.6f)));
            tasks.add(Pair.of(5, MaidAttackStrafingTask.forGun()));
        }
        tasks.add(Pair.of(5, new GunShootTargetTask(guns)));
        if (!riding) {
            tasks.add(Pair.of(5, new MaidUseShieldTask()));
        }
        return tasks;
    }

    @Override
    public AABB searchDimension(EntityMaid maid) {
        if (!holdsGun(maid)) {
            return IRangedAttackTask.super.searchDimension(maid);
        }
        // 索敌盒沿用远程任务的活动区域，距离限制在 canSee 中按女仆与目标的实际距离判定。
        AABB center = maid.hasHome() ? new AABB(maid.getHomePosition()) : maid.getBoundingBox();
        return center.inflate(searchRadius(maid));
    }

    @Override
    public float searchRadius(EntityMaid maid) {
        var range = getRangeConfig(maid);
        return range == null ? IRangedAttackTask.super.searchRadius(maid) : range.get();
    }

    @Override
    public boolean canSee(EntityMaid maid, LivingEntity target) {
        var range = getRangeConfig(maid);
        if (range == null) {
            return IRangedAttackTask.super.canSee(maid, target);
        }
        // 原版 TargetingConditions 将 0 视为无限制，并把正数射程下限设为 2 格。
        return maid.distanceTo(target) <= range.get() && IRangedAttackTask.targetConditionsTest(maid, target, range);
    }

    /** 每次按当前主手枪种选择配置。没有枪种信息时返回 null，沿用普通远程任务的判定。 */
    @Nullable
    private IConfigValue<Integer> getRangeConfig(EntityMaid maid) {
        return switch (guns.gunType(maid.getMainHandItem())) {
            case "" -> null;
            case "sniper" -> MaidConfig.MAID_GUN_LONG_DISTANCE;
            case "shotgun", "pistol", "smg" -> MaidConfig.MAID_GUN_NEAR_DISTANCE;
            default -> MaidConfig.MAID_GUN_MEDIUM_DISTANCE;
        };
    }

    @Override
    public List<Pair<String, Predicate<EntityMaid>>> getConditionDescription(EntityMaid maid) {
        return List.of(Pair.of("has_gun", this::holdsGun));
    }

    private boolean holdsGun(EntityMaid maid) {
        return isWeapon(maid, maid.getMainHandItem());
    }

    @Override
    public boolean isWeapon(EntityMaid maid, ItemStack stack) {
        return guns.isGun(stack);
    }

    @Override
    public String getMaidActionSummary() {
        return "Attack enemies with a gun";
    }

    @Override
    public void performRangedAttack(EntityMaid shooter, LivingEntity target, float distanceFactor) {
        // GunShootTargetTask 按 TaCZ 的射击结果控制冷却，不走原版蓄力射击。
    }
}
