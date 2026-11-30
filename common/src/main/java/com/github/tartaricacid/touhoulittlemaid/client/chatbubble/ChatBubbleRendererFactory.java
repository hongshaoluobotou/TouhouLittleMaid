package com.github.tartaricacid.touhoulittlemaid.client.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.EmojiChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.ImageChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.ProgressChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.TextChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.WaitingChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.EmojiChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.ImageChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.ProgressChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.TextChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.WaitingChatBubbleData;
import org.jetbrains.annotations.Nullable;

/**
 * 聊天气泡的客户端渲染器工厂。
 *
 * <p>气泡数据本身位于公共代码，渲染器依赖客户端绘制 API，因此按数据类型在此创建。
 */
public final class ChatBubbleRendererFactory {
    private ChatBubbleRendererFactory() {
    }

    /**
     * 依据气泡数据创建渲染器
     *
     * @param data     气泡数据
     * @param position 排列位置
     * @return 渲染器；未知数据类型返回 {@code null}
     */
    @Nullable
    public static IChatBubbleRenderer create(IChatBubbleData data, IChatBubbleRenderer.Position position) {
        if (data instanceof TextChatBubbleData text) {
            return new TextChatBubbleRenderer(text.text(), text.bg(), position);
        }
        if (data instanceof ImageChatBubbleData image) {
            return new ImageChatBubbleRenderer(image.width(), image.height(), image.uOffset(), image.vOffset(),
                    image.textureWidth(), image.textureHeight(), image.bg(), image.image());
        }
        if (data instanceof EmojiChatBubbleData emoji) {
            return new EmojiChatBubbleRenderer(emoji.bg());
        }
        if (data instanceof ProgressChatBubbleData progress) {
            return new ProgressChatBubbleRenderer(progress.bg(), progress.text(), progress.barBackgroundColor(),
                    progress.barForegroundColor(), progress.progress(), progress.alignCenter());
        }
        if (data instanceof WaitingChatBubbleData waiting) {
            return new WaitingChatBubbleRenderer(waiting.bg(), waiting.text(), waiting.secondaryText(), waiting.icon());
        }
        return null;
    }
}
