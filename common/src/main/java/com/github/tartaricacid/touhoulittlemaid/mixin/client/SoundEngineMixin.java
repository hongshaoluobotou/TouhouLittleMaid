package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.event.MaidSoundFrequency;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 播放前根据配置决定是否跳过女仆语音（NeoForge 通过 {@code PlaySoundEvent} 实现）。
 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @ModifyVariable(method = "play", at = @At("HEAD"), argsOnly = true)
    private SoundInstance tlm$filterMaidSound(SoundInstance instance) {
        return MaidSoundFrequency.filter(instance);
    }
}
