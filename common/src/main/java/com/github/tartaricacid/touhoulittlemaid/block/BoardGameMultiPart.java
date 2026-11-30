package com.github.tartaricacid.touhoulittlemaid.block;

import com.github.tartaricacid.touhoulittlemaid.block.properties.GomokuPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.item.context.BlockPlaceContext;

/**
 * 棋盘类方块（围棋 / 中国象棋 / 国际象棋）共用的多方块部件逻辑。
 *
 * <p>三者都是 3×3 的部件结构（中心块携带方块实体，其余 8 块为 {@link GomokuPart} 部件），
 * 其放置前的空间检测、放置后补全部件、以及拆除时整体清空的循环完全一致，抽到此处避免三份拷贝失配。
 */
final class BoardGameMultiPart {
    private BoardGameMultiPart() {
    }

    /** 由某部件方块的位置反推中心块位置。 */
    static BlockPos centerPos(BlockPos pos, GomokuPart part) {
        return pos.subtract(new Vec3i(part.getPosX(), 0, part.getPosY()));
    }

    /** 放置前检测以点击点为中心的 3×3 区域是否都能被替换（即空间足够放下整块棋盘）。 */
    static boolean canPlaceAt(BlockPlaceContext context) {
        BlockPos centerPos = context.getClickedPos();
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                if (!context.getLevel().getBlockState(centerPos.offset(i, 0, j)).canBeReplaced(context)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 放置后，把非中心的 8 个部件块补齐（中心块已在放置逻辑中设置）。与迁移前一致：仅在服务端补齐，避免客户端重复设置。 */
    static void placeParts(Level level, BlockPos pos, BlockState state, EnumProperty<GomokuPart> partProp) {
        if (level.isClientSide()) {
            return;
        }
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                BlockPos searchPos = pos.offset(i, 0, j);
                GomokuPart part = GomokuPart.getPartByPos(i, j);
                if (part != null && !part.isCenter()) {
                    level.setBlock(searchPos, state.setValue(partProp, part), Block.UPDATE_ALL);
                }
            }
        }
    }

    /** 拆除时，把中心块及其 8 个部件整体清空为空气。 */
    static void clearParts(Level world, BlockPos centerPos) {
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                world.setBlockAndUpdate(centerPos.offset(i, 0, j), Blocks.AIR.defaultBlockState());
            }
        }
    }
}
