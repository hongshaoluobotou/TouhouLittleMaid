package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.ai.layout;

import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.STTApiType;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.STTSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.aliyun.STTAliyunSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.player2.STTPlayer2Site;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.siliconflow.STTSiliconflowSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.tencent.STTTencentSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.TTSApiType;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.TTSSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.fishaudio.TTSFishAudioSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.gptsovits.TTSGptSovitsSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.minimax.TTSMiniMaxSite;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.player2.TTSPlayer2Site;
import com.github.tartaricacid.touhoulittlemaid.ai.service.tts.siliconflow.TTSSiliconflowSite;
import org.jetbrains.annotations.Nullable;

/**
 * AI 站点编辑器布局的查找表。
 *
 * <p>布局依赖客户端 GUI，因此公共侧的站点只声明 {@code formLayout()}（默认返回 {@code null}），
 * 真正的布局实例在客户端按站点 API 类型创建。
 */
public final class SiteFormLayouts {
    private SiteFormLayouts() {
    }

    /**
     * 取得 TTS 站点的编辑布局
     *
     * @return 未知站点返回 {@code null}
     */
    @Nullable
    public static TTSSiteFormLayout of(TTSSite site) {
        String apiType = site.getApiType();
        if (TTSApiType.SYSTEM.getName().equals(apiType)) {
            return new TTSSystemFormLayout(site);
        }
        if (TTSApiType.MINIMAX.getName().equals(apiType)) {
            return new TTSMiniMaxFormLayout(site);
        }
        if (TTSApiType.FISH_AUDIO.getName().equals(apiType)) {
            return new TTSFishAudioFormLayout(site);
        }
        if (TTSApiType.PLAYER2.getName().equals(apiType)) {
            return new TTSPlayer2FormLayout(site);
        }
        if (TTSApiType.SILICONFLOW.getName().equals(apiType)) {
            return new TTSSiliconflowFormLayout(site);
        }
        if (TTSApiType.GPT_SOVITS.getName().equals(apiType)) {
            return new TTSGptSovitsFormLayout(site);
        }
        return null;
    }

    /**
     * 取得 STT 站点的编辑布局
     *
     * @return 未知站点返回 {@code null}
     */
    @Nullable
    public static STTSiteFormLayout of(STTSite site) {
        String apiType = site.getApiType();
        if (STTApiType.PLAYER2.getName().equals(apiType)) {
            return new STTPlayer2FormLayout(site);
        }
        if (STTApiType.ALIYUN.getName().equals(apiType)) {
            return new STTAliyunFormLayout(site);
        }
        if (STTApiType.TENCENT.getName().equals(apiType)) {
            return new STTTencentFormLayout(site);
        }
        if (STTApiType.SILICONFLOW.getName().equals(apiType)) {
            return new STTSiliconflowFormLayout(site);
        }
        return null;
    }
}
