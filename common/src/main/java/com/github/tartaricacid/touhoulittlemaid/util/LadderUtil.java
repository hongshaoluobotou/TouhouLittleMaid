package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Optional;

/**
 * 梯子/可攀爬方块的判定工具。
 *
 * <p>各加载器提供具体的“是否为梯子”判定（{@link LadderPredicate}），
 * 这里负责实体包围盒扫描，方便处理“实体卡在梯子顶部”的情况。
 */
public final class LadderUtil {
    /**
     * 加载器侧的梯子判定
     */
    private static volatile LadderPredicate predicate = (state, level, pos, entity) -> false;

    private LadderUtil() {
    }

    /**
     * 注册加载器侧的梯子判定
     */
    public static void setPredicate(LadderPredicate ladderPredicate) {
        predicate = ladderPredicate;
    }

    /**
     * 判断单个方块是否为梯子
     */
    public static boolean isLadder(BlockState state, Level level, BlockPos pos, LivingEntity entity) {
        return predicate.test(state, level, pos, entity);
    }

    /**
     * 判断生物是否正站在梯子（或类似可攀爬方块）上
     *
     * @return 命中的方块坐标
     */
    public static Optional<BlockPos> isLivingOnLadder(BlockState state, Level level, BlockPos pos, LivingEntity entity) {
        if (entity instanceof Player && entity.isSpectator()) {
            return Optional.empty();
        }
        if (isLadder(state, level, pos, entity)) {
            return Optional.of(pos);
        }
        AABB bb = entity.getBoundingBox();
        int minX = Mth.floor(bb.minX);
        int minY = Mth.floor(bb.minY);
        int minZ = Mth.floor(bb.minZ);
        for (int y = minY; y < bb.maxY; y++) {
            for (int x = minX; x < bb.maxX; x++) {
                for (int z = minZ; z < bb.maxZ; z++) {
                    BlockPos tmp = new BlockPos(x, y, z);
                    if (isLadder(level.getBlockState(tmp), level, tmp, entity)) {
                        return Optional.of(tmp);
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * 加载器侧的梯子判定接口
     */
    @FunctionalInterface
    public interface LadderPredicate {
        boolean test(BlockState state, Level level, BlockPos pos, LivingEntity entity);
    }
}
