package com.github.tartaricacid.touhoulittlemaid.datagen.tag;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 模组定义的方块标签键。
 *
 * <p>这里只保存 {@link TagKey} 常量，供公共代码引用；
 * 实际的标签填充逻辑位于各加载器的数据生成模块。
 */
public final class MaidBlockTags {
    private MaidBlockTags() {
    }

    public static final TagKey<Block> MAID_JUMP_FORBIDDEN_BLOCK = createTagKey("maid_jump_forbidden_block");

    public static final TagKey<Block> TASK_GRASS_HARVEST = createTagKey("task_grass_harvest");

    public static final TagKey<Block> MAID_AVOID_BLOCK = createTagKey("maid_avoid_block");

    public static final TagKey<Block> ALTAR_TORII = createTagKey("altar_torii");

    public static final TagKey<Block> ALTAR_PILLAR = createTagKey("altar_pillar");

    public static final TagKey<Block> MAID_SNACK_STAND_BLOCK = createTagKey("maid_snack_stand_block");

    public static final TagKey<Block> SNACK_CABINET_FULL = createTagKey("snack_cabinet_full");

    public static final TagKey<Block> SNACK_CABINET_HALF = createTagKey("snack_cabinet_half");

    public static final TagKey<Block> MAID_BED = createTagKey("maid_bed");

    public static final TagKey<Block> CARRYON_BLOCK_BLACKLIST = createTagKey(Identifier.parse("carryon:block_blacklist"));


    public static TagKey<Block> createTagKey(String name) {
        return TagKey.create(Registries.BLOCK, IdentifierUtil.modLoc(name));
    }

    public static TagKey<Block> createTagKey(Identifier resourceLocation) {
        return TagKey.create(Registries.BLOCK, resourceLocation);
    }
}
