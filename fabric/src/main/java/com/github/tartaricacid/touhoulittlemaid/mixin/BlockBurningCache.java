package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.api.mixin.IBlockBurningCacheMixin;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Fabric 端对应 NeoForge 的 {@code BlockBurningCache} mixin。
 * <p>
 * NeoForge 版额外 {@code implements net.neoforged.neoforge.common.extensions.IBlockExtension}，
 * 而 Fabric 的 {@link Block} 并不实现该 NeoForge 专有接口，故此处仅保留与平台无关的部分
 * （{@link ItemLike} + {@link IBlockBurningCacheMixin}），为所有方块注入燃烧状态缓存字段。
 * <p>
 * common 的 {@code NodeEvaluatorBurningCacher} 经 {@code instanceof IBlockBurningCacheMixin} 命中本接口
 * 读取缓存，从而与 NeoForge 端行为/性能一致（避免每次 isBurningBlock 重算）。
 */
@Mixin(Block.class)
@SuppressWarnings("all")
public abstract class BlockBurningCache extends BlockBehaviour implements ItemLike, IBlockBurningCacheMixin {
    @Unique
    public Boolean touhou_little_maid$isBurning = null;
    @Unique
    public Boolean touhou_little_maid$cannotCache = null;

    public BlockBurningCache(Properties properties) {
        super(properties);
    }

    @Override
    public void touhou_little_maid$setBurning(boolean isBurning) {
        touhou_little_maid$isBurning = isBurning;
    }

    @Override
    public Boolean touhou_little_maid$isBurning() {
        return touhou_little_maid$isBurning;
    }

    @Override
    public void touhou_little_maid$setCannotCache(boolean cannotCache) {
        touhou_little_maid$cannotCache = cannotCache;
    }

    @Override
    public Boolean touhou_little_maid$cannotCache() {
        return touhou_little_maid$cannotCache;
    }
}
