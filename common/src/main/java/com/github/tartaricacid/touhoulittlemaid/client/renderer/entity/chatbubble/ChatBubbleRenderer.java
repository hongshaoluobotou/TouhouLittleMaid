package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;

public class ChatBubbleRenderer {
    private final EntityMaidRenderer renderer;

    public ChatBubbleRenderer(EntityMaidRenderer renderer) {
        this.renderer = renderer;
    }

    public void submit(EntityGraphics graphics) {
        var chatBubble = graphics.getRenderState().chatBubble;
        if (chatBubble == null || chatBubble.isEmpty()) {
            return;
        }

        int size = chatBubble.size();
        boolean isOdd = isOdd(size);
        int sideNum = isOdd ? size - 1 : size;
        int marginY = 16;
        int leftY = 0;
        int rightY = 0;

        // 其他的在两边
        ObjectIterator<IChatBubbleData> iterator = chatBubble.iterator();
        for (int i = 0; i < sideNum; i++) {
            if (!iterator.hasNext()) {
                break;
            }
            if (isOdd(i)) {
                IChatBubbleRenderer bubble = iterator.next().getRenderer(IChatBubbleRenderer.Position.LEFT);
                if (bubble == null) {
                    continue;
                }
                renderChatBubble(renderer, graphics, bubble, IChatBubbleRenderer.Position.LEFT, leftY);
                leftY += bubble.getHeight() + marginY;
            } else {
                IChatBubbleRenderer bubble = iterator.next().getRenderer(IChatBubbleRenderer.Position.RIGHT);
                if (bubble == null) {
                    continue;
                }
                renderChatBubble(renderer, graphics, bubble, IChatBubbleRenderer.Position.RIGHT, rightY);
                rightY += bubble.getHeight() + marginY;
            }
        }

        // 奇数位的在中间
        if (isOdd) {
            int middleY = Math.max(leftY, rightY);
            IChatBubbleData last = chatBubble.getLast();
            IChatBubbleRenderer bubble = last.getRenderer(IChatBubbleRenderer.Position.CENTER);
            if (bubble != null) {
                renderChatBubble(renderer, graphics, bubble, IChatBubbleRenderer.Position.CENTER, middleY);
            }
        }
    }

    /** HUD 居中纵向排列，多个气泡时整体缩放以免超出屏幕。 */
    public static void submitHud(GuiGraphicsExtractor gui, ChatBubbleDataCollection bubbles) {
        var visible = new ArrayList<SharedBubbleRenderer>();
        int height = 0;
        int width = 0;
        var iterator = bubbles.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getRenderer(IChatBubbleRenderer.Position.CENTER) instanceof SharedBubbleRenderer bubble) {
                visible.add(bubble);
                height += bubble.getHeight() + 20;
                width = Math.max(width, bubble.getWidth() + 10);
            }
        }
        if (visible.isEmpty()) {
            return;
        }
        var graphics = new HudBubbleGraphics(gui);
        float scale = Math.min(1f, Math.min(gui.guiHeight() * 0.45f / height, gui.guiWidth() * 0.9f / width));
        graphics.pushPose();
        graphics.translate(gui.guiWidth() / 2, gui.guiHeight() / 4 - height * scale / 2, 0);
        graphics.scale(scale);
        for (var bubble : visible) {
            graphics.translate(0, bubble.getHeight() + 10, 0);
            renderChatBubble(null, graphics, bubble, IChatBubbleRenderer.Position.CENTER, 0);
            graphics.translate(0, 10, 0);
        }
        graphics.popPose();
    }

    private static void renderChatBubble(EntityMaidRenderer renderer, BubbleGraphics graphics, IChatBubbleRenderer chatBubble,
                                         IChatBubbleRenderer.Position position, int y) {
        if (chatBubble == null) {
            return;
        }
        int offset = 5;
        int marginX = 1;

        int width = chatBubble.getWidth();
        int height = chatBubble.getHeight();
        Identifier texture = chatBubble.getBackgroundTexture();
        int bgWidth = width + 2 * offset;
        int bgHeight = height + 2 * offset;

        graphics.pushPose();
        graphics.translate(0, -y, 0);

        if (position == IChatBubbleRenderer.Position.LEFT) {
            graphics.blitNineSliced(texture, -marginX - bgWidth, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.translate(0, 0, -0.01);
            graphics.blit(texture, -marginX - 8, -8, 32, 24, 16, 16);
            graphics.translate(-marginX - bgWidth + offset, -bgHeight + offset, -0.01);
            chatBubble.render(renderer, graphics);
        } else if (position == IChatBubbleRenderer.Position.RIGHT) {
            graphics.blitNineSliced(texture, marginX, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.translate(0, 0, -0.01);
            graphics.blit(texture, marginX - 8, -8, 0, 24, 16, 16);
            graphics.translate(offset + marginX, -bgHeight + offset, -0.01);
            chatBubble.render(renderer, graphics);
        } else if (position == IChatBubbleRenderer.Position.CENTER) {
            graphics.blitNineSliced(texture, -bgWidth / 2, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.translate(0, 0, -0.01);
            graphics.blit(texture, -8, -8, 16, 24, 16, 16);
            graphics.translate(-bgWidth / 2d + offset, -bgHeight + offset, -0.01);
            chatBubble.render(renderer, graphics);
        }

        graphics.popPose();
    }

    private boolean isOdd(int number) {
        return number % 2 != 0;
    }
}
