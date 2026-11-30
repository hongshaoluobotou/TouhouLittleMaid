package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.cache;

import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.IModelInfo;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MiscConfig;
import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import com.github.tartaricacid.touhoulittlemaid.util.IconCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * 模型格子渲染：命中图标缓存时用静态纹理 blit 替代每帧实时渲染实体。
 */
public final class CacheIconDraw {
    private CacheIconDraw() {
    }

    public static void draw(GuiGraphicsExtractor graphics, int posX, int posY, IModelInfo modelInfo, Runnable fallback) {
        if (MiscConfig.MODEL_ICON_CACHE.get() && Minecraft.getInstance().getTextureManager().byPath.containsKey(modelInfo.getCacheIconId())) {
            int size = IconCache.ICON_SIZE;
            GuiTools.guiBlit(graphics, modelInfo.getCacheIconId(),
                    posX - size / 2, posY - size,
                    0, 0, size, size, size, size);
        } else {
            fallback.run();
        }
    }
}
