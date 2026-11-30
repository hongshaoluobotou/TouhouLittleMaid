package com.github.tartaricacid.touhoulittlemaid.entity.poi;

import com.github.tartaricacid.touhoulittlemaid.block.BlockPicnicMat;
import com.github.tartaricacid.touhoulittlemaid.block.BlockScarecrow;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Set;

public final class MaidPoiManager {
    // 四个状态集合均为类加载时一次性构建（不可变）。get* 方法仅在兴趣点注册（InitPoi，共 4 次）时调用，
    // 不是热路径，直接 new PoiType 即可，无需缓存。
    // 历史教训：Fabric 端 PoiType 注册时必须同时写入 PoiTypes.TYPE_BY_STATE 派生映射（见 PoiHelper.register），
    // 否则放置方块建不起 POI 记录，导致女仆的落座/棋盘/床等 POI 查询恒空。
    private static final Set<BlockState> JOYS = ImmutableList.of(
                    InitBlocks.COMPUTER.get(), InitBlocks.BOOKSHELF.get(), InitBlocks.KEYBOARD.get(),
                    InitBlocks.GOMOKU.get(), InitBlocks.CCHESS.get(), InitBlocks.WCHESS.get())
            .stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
            .collect(ImmutableSet.toImmutableSet());

    private static final Set<BlockState> BEDS = ImmutableList.of(
                    InitBlocks.PINK_MAID_BED.get(), InitBlocks.WHITE_MAID_BED.get(), InitBlocks.BLACK_MAID_BED.get(),
                    InitBlocks.YELLOW_MAID_BED.get(), InitBlocks.BLUE_MAID_BED.get(), InitBlocks.GREEN_MAID_BED.get(),
                    InitBlocks.PURPLE_MAID_BED.get())
            .stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
            .filter(blockState -> blockState.getValue(BedBlock.PART) == BedPart.HEAD)
            .filter(blockState -> !blockState.getValue(BedBlock.OCCUPIED))
            .collect(ImmutableSet.toImmutableSet());

    private static final Set<BlockState> HOME_MEAL = ImmutableList.of(InitBlocks.PICNIC_MAT.get())
            .stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
            .filter(blockState -> blockState.getValue(BlockPicnicMat.PART).isCenter())
            .collect(ImmutableSet.toImmutableSet());

    private static final Set<BlockState> SCARECROW = ImmutableList.of(InitBlocks.SCARECROW.get())
            .stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
            .filter(blockState -> blockState.getValue(BlockScarecrow.HALF) == DoubleBlockHalf.LOWER)
            .collect(ImmutableSet.toImmutableSet());

    public static PoiType getMaidBed() {
        return new PoiType(BEDS, 0, 1);
    }

    public static PoiType getJoyBlock() {
        return new PoiType(JOYS, 0, 1);
    }

    public static PoiType getHomeMeal() {
        return new PoiType(HOME_MEAL, 0, 1);
    }

    public static PoiType getScarecrow() {
        return new PoiType(SCARECROW, 0, 1);
    }
}
