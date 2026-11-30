package com.github.tartaricacid.touhoulittlemaid.client.input;

import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.DismountPackage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 下扫帚按键逻辑，加载器无关。
 */
public final class DismountBroomHandler {
    private DismountBroomHandler() {
    }

    /**
     * 触发下扫帚
     */
    public static void onKey() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        if (!STTChatHandler.isInGame()) {
            return;
        }
        NetworkHandler.sendToServer(new DismountPackage(DismountPackage.DISMOUNT_BROOM));
    }
}
