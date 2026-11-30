package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class CarryMaidHideArmEvent {
    /**
     * 抱着女仆时隐藏第一人称手臂
     */
    public static boolean shouldHideHands() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getFirstPassenger() instanceof EntityMaid;
    }
}
