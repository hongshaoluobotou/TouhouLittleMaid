package com.github.tartaricacid.touhoulittlemaid.entity.ai.edible;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.block.IMaidEdibleBlock;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;

import java.util.List;

public class MaidEdibleBlockManager implements EdibleBlockRegistry {
    private static List<IMaidEdibleBlock> EDIBLE_BLOCKS = Lists.newArrayList();

    private MaidEdibleBlockManager() {
    }

    public static void init() {
        MaidEdibleBlockManager manager = new MaidEdibleBlockManager();

        manager.add(new CakeEdible());

        // 软依赖模组的可食用方块由各加载器的兼容层注册，必须在冻结之前执行
        com.github.tartaricacid.touhoulittlemaid.platform.Platform.get()
                .registerMaidEdibleBlockCompat(manager);

        // 其余扩展通过 ILittleMaid 接口注册
        for (ILittleMaid littleMaid : TouhouLittleMaid.EXTENSIONS) {
            littleMaid.registerMaidEdibleBlock(manager);
        }
        EDIBLE_BLOCKS = ImmutableList.copyOf(EDIBLE_BLOCKS);
    }

    @Override
    public void add(IMaidEdibleBlock edibleBlock) {
        EDIBLE_BLOCKS.add(edibleBlock);
    }

    /**
     * 公共初始化阶段的可食用方块管理器实例。
     *
     * <p>软依赖模组的兼容层在初始化完成后通过本实例补充条目。
     */
    public static EdibleBlockRegistry registry() {
        return REGISTRY;
    }

    private static final EdibleBlockRegistry REGISTRY = new MaidEdibleBlockManager();

    public static List<IMaidEdibleBlock> getEdibleBlocks() {
        return EDIBLE_BLOCKS;
    }
}
