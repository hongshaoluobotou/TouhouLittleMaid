package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import com.github.tartaricacid.touhoulittlemaid.datagen.tag.MaidBlockTags;
import com.github.tartaricacid.touhoulittlemaid.util.TeleportHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

@MaidManagerDef(alias = "teleportManager", exposeView = true)
public class MaidTeleportManager {
    /**
     * 女仆传送到主人处的最大尝试次数
     */
    private static final int MAX_TELEPORT_ATTEMPTS_TIMES = 10;

    private final EntityMaid maid;

    public MaidTeleportManager(EntityMaid entityMaid) {
        maid = entityMaid;
    }

    public boolean teleportToOwner(LivingEntity owner) {
        BlockPos blockPos = owner.blockPosition();
        for (int i = 0; i < MAX_TELEPORT_ATTEMPTS_TIMES; ++i) {
            int x = randomIntInclusive(maid.getRandom(), -3, 3);
            int y = randomIntInclusive(maid.getRandom(), -1, 1);
            int z = randomIntInclusive(maid.getRandom(), -3, 3);
            if (maybeTeleportTo(owner, blockPos.getX() + x, blockPos.getY() + y, blockPos.getZ() + z)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 女仆不能穿过传送门，故接触传送门时，会瞬移走
     */
    void handlePortal() {
        if (maid.level instanceof ServerLevel && !maid.isRemoved() && maid.portalProcess != null) {
            // 女仆接触传送门（如末地折跃门/黑曜石台座，玩家俗称"祭坛"）时被设置 portalProcess，
            // 此时把她随机传送走，并加 GLOWING 描边（表现为"双手物品发光"）。
            if (TeleportHelper.teleport(maid)) {
                maid.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 1, true, false));
            }
            // 关键修复：原版 Entity#handlePortal 是清除 portalProcess（传送成功→维度切换、或离开传送门→
            // processPortalTeleportation 衰减后 hasExpired 置空）的唯一入口，而本覆写跳过了它。
            // 若不在这里把 portalProcess 清空，它就会永久非空，导致每 tick 都触发一次随机传送：
            // randomTeleport 的紫色 PORTAL 粒子 + 末影人传送音 + 持续 GLOWING 描边，且只有实体卸载才会重置。
            // 设置传送冷却可避免女仆仍贴着传送门时被反复重新挂上 portalProcess 而陷入死循环。
            maid.setPortalCooldown();
            maid.portalProcess = null;
        }
    }

    private int randomIntInclusive(RandomSource random, int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    private boolean canTeleportTo(BlockPos pos) {
        // 先检查下方方块是否在黑名单中
        BlockState blockState = maid.level().getBlockState(pos.below());
        if (blockState.is(MaidBlockTags.MAID_AVOID_BLOCK)) {
            return false;
        }

        // 再检查路径节点类型和碰撞箱
        PathType pathNodeType = WalkNodeEvaluator.getPathTypeStatic(maid, pos);
        if (pathNodeType == PathType.WALKABLE || pathNodeType == PathType.WATER) {
            BlockPos blockPos = pos.subtract(maid.blockPosition());
            return maid.level().noCollision(maid, maid.getBoundingBox().move(blockPos));
        }
        return false;
    }

    private boolean teleportTooClosed(LivingEntity owner, int x, int z) {
        return Math.abs(x - owner.getX()) < 2 && Math.abs(z - owner.getZ()) < 2;
    }

    private boolean maybeTeleportTo(LivingEntity owner, int x, int y, int z) {
        if (teleportTooClosed(owner, x, z)) {
            return false;
        } else if (!canTeleportTo(new BlockPos(x, y, z))) {
            return false;
        } else {
            maid.moveOrInterpolateTo(new Vec3(x + 0.5, y, z + 0.5), maid.getYRot(), maid.getXRot());
            maid.getNavigation().stop();
            maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            maid.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
            maid.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            maid.getBrain().eraseMemory(MemoryModuleType.PATH);
            return true;
        }
    }

    public interface View {
        MaidTeleportManager getTeleportManager();

        default boolean teleportToOwner(LivingEntity owner) {
            return getTeleportManager().teleportToOwner(owner);
        }
    }
}

