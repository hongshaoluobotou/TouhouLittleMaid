package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/** 世界与 HUD 气泡共用的绘制操作。HUD 忽略世界空间的深度偏移。 */
public interface BubbleGraphics {
    void pushPose();
    void popPose();
    void translate(double x, double y, double z);
    void rotateZ(float degrees);
    void scale(float factor);

    void fill(int x1, int y1, int x2, int y2, int color);

    void drawString(FormattedCharSequence text, float x, float y, int color, boolean shadow);

    default void drawString(Component text, int x, int y, int color, boolean shadow) {
        drawString(text.getVisualOrderText(), x, y, color, shadow);
    }

    void blit(Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight);

    default void blit(Identifier texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, u, v, width, height, 256, 256);
    }

    void blitNineSliced(Identifier texture, int x, int y, int width, int height, int sliceWidth, int sliceHeight,
                        int uWidth, int vHeight, int textureX, int textureY);
}
