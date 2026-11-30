package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.function.Predicate;

/**
 * 多个"找方块"任务（床 / joy / 棋盘 / 野餐垫 / 蜂巢）的 POI 查询逻辑完全一致：
 * 以女仆搜索点为圆心、home 半径为范围，取最近的、满足类型与额外过滤条件的 POI 方块。
 * 统一在此实现，避免每个任务各复制一遍 getInRange + 距离比较（含 Occupancy.ANY 的语义）。
 */
final class MaidPoiFinders {
    private MaidPoiFinders() {
    }

    @Nullable
    static BlockPos findNearest(ServerLevel world, EntityMaid maid,
                                Predicate<Holder<PoiType>> poiType,
                                @Nullable Predicate<BlockPos> extraFilter) {
        BlockPos center = maid.getBrainSearchPos();
        int range = (int) maid.getHomeRadius();
        return world.getPoiManager().getInRange(poiType, center, range, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(pos -> extraFilter == null || extraFilter.test(pos))
                .min(Comparator.comparingDouble(pos -> pos.distSqr(maid.blockPosition())))
                .orElse(null);
    }
}
