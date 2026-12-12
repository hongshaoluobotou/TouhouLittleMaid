package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.client.overlay.BroomTipsOverlay;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.MaidTipsOverlay;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.ShowPowerOverlay;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

/**
 * Fabric 端的 HUD 叠加层注册。
 */
public final class FabricHudRegistrations {
    private FabricHudRegistrations() {
    }

    /**
     * 注册三层 HUD：女仆提示、扫帚提示、P 点显示
     */
    public static void register() {
        MaidTipsOverlay.init();
        HudElementRegistry.addLast(IdentifierUtil.modLoc("tlm_maid_tips"), new MaidTipsOverlay()::render);
        HudElementRegistry.addLast(IdentifierUtil.modLoc("tlm_broom_tips"), new BroomTipsOverlay()::render);
        HudElementRegistry.addLast(IdentifierUtil.modLoc("tlm_show_power"), new ShowPowerOverlay()::render);
    }
}
