package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.cache;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.texture.CacheIconTexture;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.IModelInfo;
import com.github.tartaricacid.touhoulittlemaid.util.IconCache;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import javax.annotation.Nullable;
import java.util.Queue;

import static com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.LOGGER;

/**
 * 模型图标缓存屏幕。
 *
 * <p>上游每帧画 5 个模型后「同步」截全屏并就地裁剪。26.3 的 GUI 是延迟提取 + GPU
 * 异步截图，无法在同一帧同步拿像素。这里改为状态机：
 * <ol>
 *   <li>{@link #extractRenderState} 每帧把队首模型画到屏幕左上角；</li>
 *   <li>{@link #onGuiFrameSubmitted()}（由 {@code GuiRendererMixin} 在 GUI 提交帧末调用）
 *       发起一次异步截图；</li>
 *   <li>截图回调在渲染线程裁剪 + 注册纹理，再推进队首。回调完成即推进，吞吐不受限。</li>
 * </ol>
 */
public class CacheScreen<E extends IModelInfo> extends Screen {
    private static final Marker MARKER = MarkerManager.getMarker("CacheScreen");
    /** 截图时模型绘制区域的物理像素边长，与上游一致（256）。 */
    private static final int CAPTURE_SIZE = 256;

    private final Screen parent;
    private final Queue<E> modelInfos;
    private final EntityRender<E> entityRender;
    private final int totalCount;
    private final long startTime;

    private @Nullable E currentInfo;
    private boolean awaitingScreenshot = false;
    private boolean finished = false;

    public CacheScreen(Screen parent, Queue<E> modelInfos, EntityRender<E> entityRender) {
        super(Component.literal("Cache Screen"));
        this.parent = parent;
        this.modelInfos = modelInfos;
        this.entityRender = entityRender;
        this.totalCount = modelInfos.size();
        this.startTime = System.nanoTime();
    }

    @Override
//#if MC<260400
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#else
    public void extractRenderState(GuiGraphicsExtractor graphics) {
//#endif
//#if MC<260400
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#else
        super.extractRenderState(graphics);
//#endif
        if (finished) {
            return;
        }

        if (currentInfo == null && !modelInfos.isEmpty()) {
            currentInfo = modelInfos.peek();
        }
        if (currentInfo != null) {
            drawModel(graphics, currentInfo);
        }

        int finishSize = totalCount - modelInfos.size();
        graphics.centeredText(font, Component.translatable("gui.touhou_little_maid.cache_screen.progress", finishSize, totalCount),
                this.width / 2, this.height - 42, 0xFFFFFF);
        graphics.centeredText(font, Component.translatable("gui.touhou_little_maid.cache_screen.desc"),
                this.width / 2, this.height - 30, 0xFFFFFF);
    }

    private void drawModel(GuiGraphicsExtractor graphics, E modelInfo) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        double guiScale = Minecraft.getInstance().getWindow().getGuiScale();
        int scaleModified = (int) Math.ceil((double) CAPTURE_SIZE / guiScale);

        // 填充背景色，截图后会被转成透明。高度多 2 像素以覆盖实体超出部分（对齐上游）。
        graphics.fill(0, 0, scaleModified, scaleModified + 2, IconCache.BACKGROUND_COLOR);
        entityRender.render(graphics, 0, 0, modelInfo, scaleModified);
    }

    /** 由 {@code GuiRendererMixin} 在 GUI 提交帧末调用。 */
    public static void onGuiFrameSubmitted() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof CacheScreen<?> screen) {
            screen.requestCapture();
        }
    }

    private void requestCapture() {
        if (awaitingScreenshot || finished || currentInfo == null) {
            return;
        }
        awaitingScreenshot = true;
        IconCache.takeScreenshot(image -> Minecraft.getInstance().execute(() -> onCaptured(image)));
    }

    private void onCaptured(NativeImage fullFrame) {
        E info = currentInfo;
        try {
            if (info != null) {
                NativeImage icon = IconCache.exportImageFromScreenshot(fullFrame, CAPTURE_SIZE, IconCache.BACKGROUND_COLOR_SHIFTED);
                icon = IconCache.ensureIconSize(icon);
                //#if MC<260400
                Minecraft.getInstance().getTextureManager()
                        .register(info.getCacheIconId(), new CacheIconTexture(info.getModelId(), icon));
                //#else
                Minecraft.getInstance().getTextureManager()
                        .registerProvider(info.getCacheIconId(), new CacheIconTexture(info.getModelId(), icon));
                //#endif
                CacheIconDraw.register(info.getCacheIconId());
            }
        } catch (Exception e) {
            LOGGER.error(MARKER, "Failed to cache model icon for {}", info == null ? "unknown" : info.getModelId(), e);
        } finally {
            fullFrame.close();
            if (info != null && !modelInfos.isEmpty() && modelInfos.peek() == info) {
                modelInfos.poll();
            }
            currentInfo = null;
            awaitingScreenshot = false;
        }

        if (modelInfos.isEmpty()) {
            finish();
        }
    }

    private void finish() {
        finished = true;
        double timeCost = (System.nanoTime() - startTime) / 1_000_000_000.0;
        LOGGER.info(MARKER, "Cache icon time: {} seconds", timeCost);
        ScreenUtil.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** 把一个模型画到屏幕左上角指定区域，供截图裁剪。 */
    public interface EntityRender<E extends IModelInfo> {
        void render(GuiGraphicsExtractor graphics, int posX, int posY, E modelInfo, int scaleModified);
    }
}
