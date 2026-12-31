package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer;

/** 可在实体和 HUD 上绘制的气泡。保留扩展模组原有的实体渲染接口。 */
public interface SharedBubbleRenderer extends IChatBubbleRenderer {
    void render(BubbleGraphics graphics);

    @Override
    default void render(Object renderer, Object graphics) {
        render((BubbleGraphics) graphics);
    }
}
