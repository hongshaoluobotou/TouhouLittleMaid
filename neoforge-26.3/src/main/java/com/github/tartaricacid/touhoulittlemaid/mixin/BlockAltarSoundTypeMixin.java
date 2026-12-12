package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.block.BlockAltar;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//#if MC<260400
import net.minecraft.world.level.block.SoundType;
//#else
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//#endif
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * 恢复祭坛动态音效：存放在祭坛中的方块不同，挖掘/踩踏/放置音效应随之变化。
 *
 * <p>原版（迁移前 NeoForge）覆写的是 NeoForge 专有的 4 参敏感版 {@code getSoundType}；
 * 该签名在 Fabric 的 {@code Block} 上不存在，故不能写在 common 类里。这里通过 NeoForge
 * 的 {@link IBlockExtension}（{@code Block} 已实现该接口）在加载器侧恢复逻辑。
 * 调用链：{@code BlockState.getSoundType(level, pos, entity)} →
 * {@code IBlockStateExtension.getSoundType} →
 * {@code IBlockExtension.getSoundType(state, level, pos, entity)}。
 */
@Mixin(BlockAltar.class)
@SuppressWarnings("all")
public abstract class BlockAltarSoundTypeMixin implements IBlockExtension {
    @Unique
    private Optional<BlockEntityAltar> touhou_little_maid$getAltar(LevelReader world, BlockPos pos) {
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof BlockEntityAltar altar) {
            return Optional.of(altar);
        }
        return Optional.empty();
    }

    @Override
//#if MC<260400
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return this.touhou_little_maid$getAltar(level, pos).map(altar -> {
            BlockState storageState = altar.getStorageState();
            if (storageState.getBlock() instanceof BlockAltar) {
                return SoundType.STONE;
            }
            return storageState.getSoundType(level, pos, entity);
        }).orElse(state.getSoundType());
    }
//#else
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return this.touhou_little_maid$getAltar(level, pos).map(altar -> {
            BlockState stored = altar.getStorageState();
            return stored.getBlock() instanceof BlockAltar ? Optional.of(BlockSoundSets.STONE)
                    : ((IBlockExtension) stored.getBlock()).getSounds(stored, level, pos, entity);
        }).orElseGet(state::getSounds);
    }
//#endif
}
