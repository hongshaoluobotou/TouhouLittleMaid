package com.github.tartaricacid.touhoulittlemaid.client.overlay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * 跨加载器的 HUD 叠加层接口。
 *
 * <p>NeoForge 侧的 {@code GuiLayer} 与它签名一致，Fabric 侧由 {@code HudRenderCallback} 驱动。
 */
@FunctionalInterface
public interface IHudLayer {
//#if MC<260400
    void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker);
//#else
    void render(GuiGraphicsExtractor guiGraphics);
//#endif
}
