package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.SharedBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.BubbleGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import javax.annotation.Nullable;

public class WaitingChatBubbleRenderer implements SharedBubbleRenderer {
    private static final float SECONDARY_TEXT_SCALE = 0.5f;

    private final Font font;
    private final int width;
    private final int height;
    private final Identifier bg;
    private final Component text;
    private final @Nullable Component secondaryText;
    private final Identifier icon;

    public WaitingChatBubbleRenderer(Identifier bg, Component text, @Nullable Component secondaryText, Identifier icon) {
        this.font = Minecraft.getInstance().font;
        this.bg = bg;
        this.text = text;
        this.secondaryText = secondaryText;
        this.icon = icon;

        int mainWidth = font.width(text);
        if (secondaryText == null) {
            this.width = mainWidth;
            this.height = 16;
        } else {
            int secondaryWidth = Math.round(font.width(secondaryText) * SECONDARY_TEXT_SCALE);
            this.width = Math.max(mainWidth, secondaryWidth);
            this.height = font.lineHeight + Math.round(font.lineHeight * SECONDARY_TEXT_SCALE) + 3;
        }
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public int getWidth() {
        return this.width + 18;
    }

    @Override
    public void render(BubbleGraphics graphics) {
        graphics.pushPose();
        float time = (Util.getMillis() % 3600);
        graphics.translate(8, this.height / 2f, 0);
        graphics.rotateZ(time);
        graphics.blit(this.icon, -8, -8, 0, 0, 16, 16, 16, 16);
        graphics.popPose();

        if (this.secondaryText == null) {
            graphics.drawString(this.text, 18, (this.height - font.lineHeight) / 2 + 1, 0xFF000000, false);
        } else {
            graphics.drawString(this.text, 18, 2, 0xFF000000, false);

            graphics.pushPose();
            graphics.translate(18, font.lineHeight + 1, 0);
            graphics.scale(SECONDARY_TEXT_SCALE);
            graphics.drawString(this.secondaryText, 0, 5, 0xFF666666, false);
            graphics.popPose();
        }
    }

    @Override
    public Identifier getBackgroundTexture() {
        return this.bg;
    }
}
