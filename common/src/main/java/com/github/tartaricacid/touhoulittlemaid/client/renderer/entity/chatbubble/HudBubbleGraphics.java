package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

record HudBubbleGraphics(GuiGraphicsExtractor graphics) implements BubbleGraphics {
    @Override
    public void pushPose() {
        graphics.pose().pushMatrix();
    }

    @Override
    public void popPose() {
        graphics.pose().popMatrix();
    }

    @Override
    public void translate(double x, double y, double z) {
        graphics.pose().translate((float) x, (float) y);
    }

    @Override
    public void rotateZ(float degrees) {
        graphics.pose().rotate((float) Math.toRadians(degrees));
    }

    @Override
    public void scale(float factor) {
        graphics.pose().scale(factor, factor);
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    @Override
    public void drawString(FormattedCharSequence text, float x, float y, int color, boolean shadow) {
        graphics.text(Minecraft.getInstance().font, text, Math.round(x), Math.round(y), color, shadow);
    }

    @Override
    public void blit(Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        GuiTools.guiBlit(graphics, texture, x, y, (int) u, (int) v, width, height, textureWidth, textureHeight);
    }

    @Override
    public void blitNineSliced(Identifier texture, int x, int y, int width, int height, int sliceWidth, int sliceHeight,
                               int uWidth, int vHeight, int textureX, int textureY) {
        GuiTools.blitNineSliced(graphics, texture, x, y, width, height, sliceWidth, sliceHeight, uWidth, vHeight, textureX, textureY);
    }
}
