package com.github.tartaricacid.touhoulittlemaid.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * 钓钩开放水域检测。原 {@code MaidFishingHook} 用 {@code BlockPos.betweenClosedStream().map().reduce()}
 * 实现，在钓鱼期间每 tick 都会被调用（每次扫描 5×5×4 个方块），产生 Stream/Spliterator 及每个方块的
 * BlockPos 装箱分配。抽成同包辅助类后改为 int 三重循环 + 复用 {@link BlockPos.MutableBlockPos}，
 * 彻底消除这部分每 tick 的分配，且行为与原 reduce（相邻类型不一致即判 INVALID）逐字等价。
 */
final class OpenWaterChecker {
    private OpenWaterChecker() {
    }

    static MaidFishingHook.OpenWaterType forArea(Level level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        MaidFishingHook.OpenWaterType result = MaidFishingHook.OpenWaterType.INVALID;
        boolean first = true;
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    MaidFishingHook.OpenWaterType type = forBlock(level, mpos, x, y, z);
                    if (first) {
                        result = type;
                        first = false;
                    } else if (result != type) {
                        // 与原 reduce 一致：任意两个相邻方块类型不同即判 INVALID，且结果不可逆
                        return MaidFishingHook.OpenWaterType.INVALID;
                    }
                }
            }
        }
        return result;
    }

    private static MaidFishingHook.OpenWaterType forBlock(Level level, BlockPos.MutableBlockPos mpos, int x, int y, int z) {
        mpos.set(x, y, z);
        BlockState blockState = level.getBlockState(mpos);
        if (!blockState.isAir() && !blockState.is(Blocks.LILY_PAD)) {
            FluidState fluidState = blockState.getFluidState();
            return fluidState.is(FluidTags.WATER) && fluidState.isSource()
                    && blockState.getCollisionShape(level, mpos).isEmpty()
                    ? MaidFishingHook.OpenWaterType.INSIDE_WATER
                    : MaidFishingHook.OpenWaterType.INVALID;
        }
        return MaidFishingHook.OpenWaterType.ABOVE_WATER;
    }
}
