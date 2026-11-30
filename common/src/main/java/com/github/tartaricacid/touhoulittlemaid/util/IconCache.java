package com.github.tartaricacid.touhoulittlemaid.util;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.GameRenderer;

import java.util.function.Consumer;

/**
 * 模型图标缓存工具。
 *
 * <p>Refer: https://github.com/CyclopsMC/IconExporter/ (MIT)
 *
 * <p>26.3 的 {@link Screenshot#takeScreenshot} 是 GPU 异步回调，且移除了同步的
 * {@code takeScreenshot(RenderTarget)}，因此这里改为把「裁剪 + 背景转透明」拆成
 * 纯图片的 {@link #processScreenshot(NativeImage, int, int)}，由缓存屏幕在异步回调中调用。
 */
public final class IconCache {
    /**
     * ARGB 背景色（渲染时填充），用于与截图比对后转透明。
     */
    public static final int BACKGROUND_COLOR = 0xFF_00_FF_00;
    /**
     * 26.3 的 {@link NativeImage#getPixel(int, int)} 返回 ARGB；截图底色仍是同值。
     */
    public static final int BACKGROUND_COLOR_SHIFTED = 0xFF_00_FF_00;

    /** 缓存图标的最终尺寸（正方形）。 */
    public static final int ICON_SIZE = 24;

    private IconCache() {
    }

    /**
     * 26.3 风格：异步截取主渲染目标，回调在渲染线程给出 {@link NativeImage}。
     *
     * @param consumer 截图结果消费者（渲染线程）
     */
    public static void takeScreenshot(Consumer<NativeImage> consumer) {
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        Screenshot.takeScreenshot(gameRenderer.mainRenderTarget(), consumer);
    }

    /**
     * 从整帧截图的左上角裁出 {@code size x size} 区域，并把背景色像素转成透明。
     *
     * @param full           整帧截图（本方法不关闭，由调用方统一 close）
     * @param size           目标正方形边长
     * @param backgroundColor 需要转为透明的颜色（ARGB）
     * @return 裁剪并处理好的图标图像，调用方负责 close
     */
    public static NativeImage exportImageFromScreenshot(NativeImage full, int size, int backgroundColor) {
        NativeImage image = cropTopLeft(full, size);
        makeBackgroundTransparent(image, backgroundColor);
        return image;
    }

    /**
     * 裁剪整帧截图左上角的 size x size 区域。
     */
    public static NativeImage cropTopLeft(NativeImage source, int size) {
        int w = Math.min(size, source.getWidth());
        int h = Math.min(size, source.getHeight());
        NativeImage sub = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                sub.setPixel(x, y, source.getPixel(x, y));
            }
        }
        return sub;
    }

    /**
     * 把与背景色一致的像素设为全透明。
     */
    public static void makeBackgroundTransparent(NativeImage image, int backgroundColor) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getPixel(x, y) == backgroundColor) {
                    image.setPixel(x, y, 0);
                }
            }
        }
    }

    /**
     * 把处理后的图像缩放到 {@link #ICON_SIZE} 并转为 {@link DynamicTexture} 所需格式。
     * 若已是目标尺寸则直接返回原对象。
     */
    public static NativeImage ensureIconSize(NativeImage image) {
        if (image.getWidth() == ICON_SIZE && image.getHeight() == ICON_SIZE) {
            return image;
        }
        NativeImage scaled = new NativeImage(ICON_SIZE, ICON_SIZE, false);
        for (int y = 0; y < ICON_SIZE; y++) {
            for (int x = 0; x < ICON_SIZE; x++) {
                int sx = x * image.getWidth() / ICON_SIZE;
                int sy = y * image.getHeight() / ICON_SIZE;
                scaled.setPixel(x, y, image.getPixel(sx, sy));
            }
        }
        image.close();
        return scaled;
    }
}
