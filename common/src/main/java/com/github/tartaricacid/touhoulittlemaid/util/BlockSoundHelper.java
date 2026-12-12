package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundSource;
//#if MC<260400
import net.minecraft.sounds.SoundEvent;
//#endif

public final class BlockSoundHelper {
    private BlockSoundHelper() {
    }

    public static void playPlacementSound(Level level, BlockPos pos, BlockState state) {
        //#if MC<260400
        var sound = state.getSoundType();
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        //#else
        var sound = state.getSounds(level);
        sound.placeSound().ifPresent(event -> level.playSound(null, pos, event.value(), SoundSource.BLOCKS,
                (sound.volume() + 1.0F) / 2.0F, sound.pitch() * 0.8F));
        //#endif
    }

    public static void playGateSound(Level level, BlockPos pos, BlockState state, Entity entity, boolean opening) {
        //#if MC<260400
        var sound = state.getSoundType();
        SoundEvent event = opening ? sound.getPlaceSound() : sound.getBreakSound();
        level.playSound(entity, pos, event, SoundSource.BLOCKS, 1.0F,
                level.getRandom().nextFloat() * 0.1F + 0.9F);
        //#else
        var sound = state.getSounds(level);
        var event = opening ? sound.placeSound() : sound.breakSound();
        event.ifPresent(value -> level.playSound(entity, pos, value.value(), SoundSource.BLOCKS,
                1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F));
        //#endif
    }
}
