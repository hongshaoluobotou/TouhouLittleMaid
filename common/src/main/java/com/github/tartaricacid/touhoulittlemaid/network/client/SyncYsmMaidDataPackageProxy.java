package com.github.tartaricacid.touhoulittlemaid.network.client;

import com.github.tartaricacid.touhoulittlemaid.compat.ysm.event.UpdateRemoteStructEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncYsmMaidDataPackage;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

public final class SyncYsmMaidDataPackageProxy {
    public static void handle(SyncYsmMaidDataPackage message) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(message.entityId());
        if (!(entity instanceof EntityMaid maid)) {
            return;
        }
        Platform.get().postEvent(new UpdateRemoteStructEvent(maid, message.roamingVars()));
        if (message.isRouletteAnimPlaying()) {
            maid.playRouletteAnim(message.rouletteAnim());
        } else {
            maid.stopRouletteAnim();
        }
    }
}
