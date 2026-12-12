package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.sound.ICustomStreamSoundInstance;
import net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletableFuture;

/**
 * 把自定义音频流接入 Fabric 的音效扩展接口。
 *
 * <p>NeoForge 通过扩展 {@code SoundInstance} 提供 {@code getStream}；
 * Fabric 侧的等价能力是 {@link FabricSoundInstance#getAudioStream}，由 fabric-sound-api 在
 * 音效引擎中接手。自定义流实例本身同时提供 {@code getStream}（NeoForge 端使用），
 * 这里只需把它们桥接回 Fabric 的接口。
 */
@Mixin(SoundInstance.class)
public interface SoundInstanceCustomStreamMixin extends SoundInstance, FabricSoundInstance {
    @Override
    @SuppressWarnings("removal")
    default CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary library, Identifier path, boolean looping) {
        if (this instanceof ICustomStreamSoundInstance custom) {
            SoundInstance instance = (SoundInstance) this;
            CompletableFuture<AudioStream> stream = custom.tlm$getCustomStream(library, instance.getSound(), looping);
            if (stream != null) {
                return stream;
            }
        }
        return library.getStream(path, looping);
    }
}
