package com.github.tartaricacid.touhoulittlemaid.client.input;

import com.github.tartaricacid.touhoulittlemaid.ai.manager.entity.STTCallback;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.site.AvailableSites;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.STTConfig;
import com.github.tartaricacid.touhoulittlemaid.ai.service.stt.STTSite;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.AIConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitSounds;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * 语音输入（STT）按键逻辑，加载器无关。
 *
 * <p>各加载器在按键事件中调用 {@link #onKey(int)}，按下开始录音，松开结束录音。
 */
public final class STTChatHandler {
    private STTChatHandler() {
    }

    /**
     * 处理按键动作
     *
     * @param action {@link InputConstants#PRESS} 或 {@link InputConstants#RELEASE}
     */
    public static void onKey(int action) {
        if (!AIConfig.LLM_ENABLED.get()) {
            return;
        }
        if (!AIConfig.STT_ENABLED.get()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        if (!isInGame()) {
            return;
        }
        MaidKeyMappings.STT_CHAT_KEY.consumeClick();
        if (action == InputConstants.PRESS) {
//#if MC<260400
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(InitSounds.RECORDING_START.get(), 1f));
//#else
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(InitSounds.RECORDING_START.get())));
//#endif
            getNearestMaid(player, STTChatHandler::sttStart, true);
            return;
        }
        if (action == InputConstants.RELEASE) {
//#if MC<260400
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(InitSounds.RECORDING_END.get(), 1f));
//#else
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(InitSounds.RECORDING_END.get())));
//#endif
            getNearestMaid(player, STTChatHandler::sttStop, false);
        }
    }

    /**
     * 判断当前是否处于可以接受游戏内按键的状态
     */
    public static boolean isInGame() {
        Minecraft mc = Minecraft.getInstance();
        // 不能是加载界面
        if (ScreenUtil.hasOverlay()) {
            return false;
        }
        // 不能打开任何 GUI
        if (ScreenUtil.getScreen() != null) {
            return false;
        }
        // 当前窗口捕获鼠标操作
        if (!mc.mouseHandler.isMouseGrabbed()) {
            return false;
        }
        // 选择了当前窗口
        return mc.isWindowActive();
    }

    private static void getNearestMaid(LocalPlayer player, Consumer<EntityMaid> consumer, boolean isStart) {
        Level level = player.level;
        int range = AIConfig.MAID_CAN_CHAT_DISTANCE.get();
        AABB aabb = player.getBoundingBox().inflate(range);
        List<EntityMaid> maids = level.getEntitiesOfClass(EntityMaid.class, aabb, maid -> maid.isOwnedBy(player) && maid.isAlive());
        maids.sort(Comparator.comparingDouble(maid -> maid.distanceToSqr(player)));
        if (!maids.isEmpty()) {
            consumer.accept(maids.get(0));
            return;
        }
        if (isStart) {
            player.sendSystemMessage(Component.translatable("ai.touhou_little_maid.chat.stt.no_maid_found", range));
        }
    }

    private static void sttStart(EntityMaid maid) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        STTSite sttSite = AvailableSites.getSTTSite(AIConfig.STT_TYPE.get().getName());
        if (!sttSite.enabled()) {
            player.sendSystemMessage(Component.translatable("ai.touhou_little_maid.chat.stt.empty"));
            return;
        }
        tryToStart(maid, player, sttSite);
    }

    private static void tryToStart(EntityMaid maid, LocalPlayer player, STTSite sttSite) {
        STTConfig config = new STTConfig();
        STTCallback callback = new STTCallback(player, maid);
        sttSite.client().startRecord(config, callback);
    }

    private static void sttStop(EntityMaid maid) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        STTSite sttSite = AvailableSites.getSTTSite(AIConfig.STT_TYPE.get().getName());
        if (sttSite.enabled()) {
            STTConfig config = new STTConfig();
            STTCallback callback = new STTCallback(player, maid);
            sttSite.client().stopRecord(config, callback);
        }
    }
}
