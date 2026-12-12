package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.client.input.DismountBroomHandler;
import com.github.tartaricacid.touhoulittlemaid.client.input.MaidKeyMappings;
import com.github.tartaricacid.touhoulittlemaid.client.input.STTChatHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;

/**
 * Fabric 端的按键注册与轮询。
 *
 * <p>Fabric 没有 NeoForge 的按键事件，这里在每个客户端 tick 消费按键点击。
 */
public final class FabricClientKeyBindings {
    private FabricClientKeyBindings() {
    }

    /**
     * 语音按键的上一次按下状态，用于检测“松开”事件并触发 RELEASE。
     */
    private static boolean sttKeyDown = false;

    /**
     * 注册按键
     */
    public static void register() {
        KeyMappingHelper.registerKeyMapping(MaidKeyMappings.STT_CHAT_KEY);
        KeyMappingHelper.registerKeyMapping(MaidKeyMappings.DISMOUNT_KEY);
    }

    /**
     * 每个客户端 tick 检查按键
     */
    public static void tick(Minecraft client) {
        // 语音输入：按下开始录音（PRESS），松开结束录音（RELEASE）。
        // Fabric 没有按键事件，这里通过 consumeClick 检测按下，通过 isDown 状态变化检测松开。
        while (MaidKeyMappings.STT_CHAT_KEY.consumeClick()) {
            STTChatHandler.onKey(InputConstants.PRESS);
        }
        boolean down = MaidKeyMappings.STT_CHAT_KEY.isDown();
        if (sttKeyDown && !down) {
            STTChatHandler.onKey(InputConstants.RELEASE);
        }
        sttKeyDown = down;

        while (MaidKeyMappings.DISMOUNT_KEY.consumeClick()) {
            DismountBroomHandler.onKey();
        }
    }
}
