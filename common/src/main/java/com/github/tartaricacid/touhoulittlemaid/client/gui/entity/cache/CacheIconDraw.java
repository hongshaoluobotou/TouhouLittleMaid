package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.cache;

import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.IModelInfo;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MiscConfig;
import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import com.github.tartaricacid.touhoulittlemaid.util.IconCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 模型格子渲染：命中图标缓存时用静态纹理 blit 替代每帧实时渲染实体。
 */
public final class CacheIconDraw {
    private static final Set<Identifier> REGISTERED_ICONS = ConcurrentHashMap.newKeySet();

    private CacheIconDraw() {
    }

    public static void draw(GuiGraphicsExtractor graphics, int posX, int posY, IModelInfo modelInfo, Runnable fallback) {
        if (MiscConfig.MODEL_ICON_CACHE.get() && REGISTERED_ICONS.contains(modelInfo.getCacheIconId())) {
            int size = IconCache.ICON_SIZE;
            GuiTools.guiBlit(graphics, modelInfo.getCacheIconId(),
                    posX - size / 2, posY - size,
                    0, 0, size, size, size, size);
        } else {
            fallback.run();
        }
    }

    public static void register(Identifier iconId) {
        REGISTERED_ICONS.add(iconId);
    }
}
