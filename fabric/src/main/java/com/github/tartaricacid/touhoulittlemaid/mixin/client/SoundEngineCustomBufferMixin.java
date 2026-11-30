package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.api.client.sound.ICustomSoundBuffer;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * 把女仆语音包的自定义音频缓冲接入 Fabric 的音效引擎。
 *
 * <p>NeoForge 侧由 {@code PlaySoundSourceEvent} 在声道上挂载自定义缓冲；Fabric 没有等价事件，
 * 因此这里在 {@link SoundEngine#play} 取静态缓冲时替换为语音包内的音频数据。
 * 语音包缺失时返回 {@code null}，回退到原版的空音频占位资源。
 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineCustomBufferMixin {
    @Unique
    private static final ThreadLocal<SoundInstance> TLM_CURRENT_INSTANCE = new ThreadLocal<>();

    @Inject(method = "play", at = @At("HEAD"))
    private void tlm$captureInstance(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        TLM_CURRENT_INSTANCE.set(instance);
    }

    @Inject(method = "play", at = @At("RETURN"))
    private void tlm$clearInstance(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        TLM_CURRENT_INSTANCE.remove();
    }

    @Redirect(method = "play", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/SoundBufferLibrary;getCompleteBuffer(Lnet/minecraft/resources/Identifier;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<SoundBuffer> tlm$useCustomBuffer(SoundBufferLibrary library, Identifier path) {
        SoundInstance instance = TLM_CURRENT_INSTANCE.get();
        if (instance instanceof ICustomSoundBuffer custom) {
            SoundBuffer buffer = custom.getSoundBuffer();
            if (buffer != null) {
                return CompletableFuture.completedFuture(buffer);
            }
        }
        return library.getCompleteBuffer(path);
    }
}
