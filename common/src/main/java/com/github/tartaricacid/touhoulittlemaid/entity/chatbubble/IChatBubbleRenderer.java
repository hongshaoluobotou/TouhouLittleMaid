package com.github.tartaricacid.touhoulittlemaid.entity.chatbubble;

import net.minecraft.resources.Identifier;

public interface IChatBubbleRenderer {
    /**
     * 气泡框高度
     *
     * @return 高度
     */
    int getHeight();

    /**
     * 气泡框宽度
     *
     * @return 宽度
     */
    int getWidth();

    /**
     * 渲染气泡框内部
     *
     * <p>参数类型由各加载器在客户端侧提供：{@code renderer} 为女仆实体渲染器，
     * {@code graphics} 为渲染工具，实现类可直接强转。
     *
     * @param renderer 女仆实体渲染器
     * @param graphics 渲染工具
     */
    void render(Object renderer, Object graphics);

    /**
     * 获取气泡框背景纹理
     */
    Identifier getBackgroundTexture();

    /**
     * 渲染位置，是在左侧，右侧还是中间
     */
    enum Position {
        LEFT,
        RIGHT,
        CENTER
    }
}
