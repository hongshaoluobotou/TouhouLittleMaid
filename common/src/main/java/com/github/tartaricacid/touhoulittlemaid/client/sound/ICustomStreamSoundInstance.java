package com.github.tartaricacid.touhoulittlemaid.client.sound;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;

import java.util.concurrent.CompletableFuture;

/**
 * 自定义音频流的音效实例扩展。
 *
 * <p>NeoForge 扩展了 {@code SoundInstance#getStream} 用于接管音频流，
 * 原版没有该方法；这里通过 mixin 让音效引擎优先使用本接口提供的流。
 */
public interface ICustomStreamSoundInstance {
    /**
     * 提供自定义音频流
     *
     * @return 没有自定义流时返回 {@code null}
     */
    CompletableFuture<AudioStream> tlm$getCustomStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping);

    /**
     * 兼容性辅助：原版环境下没有 {@code getStream}，统一走这里判断
     */
    static boolean isCustomStreamInstance(SoundInstance instance) {
        return instance instanceof ICustomStreamSoundInstance;
    }
}
