package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.client.sound.data.MaidSoundInstance;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.jetbrains.annotations.Nullable;

/**
 * 女仆语音的播放频率过滤（加载器无关）。
 *
 * <p>NeoForge 通过 {@code PlaySoundEvent} 调用，Fabric 通过 {@code SoundEngine} 的 mixin 调用。
 */
public final class MaidSoundFrequency {
    private MaidSoundFrequency() {
    }

    /**
     * 按配置决定是否播放该音效
     *
     * @return 应当播放时返回原实例，否则返回 {@code null}
     */
    @Nullable
    public static SoundInstance filter(@Nullable SoundInstance instance) {
        if (!(instance instanceof MaidSoundInstance maidSoundInstance)) {
            return instance;
        }
        EntityMaid maid = maidSoundInstance.getMaid();
        if (maid == null) {
            return null;
        }
        double soundFrequency = maid.getConfigManager().getSoundFreq();
        soundFrequency = soundFrequency * MaidConfig.GLOBAL_MAID_SOUND_FREQUENCY.get() / 100;
        if (soundFrequency < 1 && !maidSoundInstance.isTestSound() && Math.random() > soundFrequency) {
            return null;
        }
        return instance;
    }
}
