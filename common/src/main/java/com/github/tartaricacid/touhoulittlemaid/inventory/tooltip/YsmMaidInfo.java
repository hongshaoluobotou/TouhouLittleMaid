package com.github.tartaricacid.touhoulittlemaid.inventory.tooltip;

import org.apache.commons.lang3.StringUtils;

/**
 * 女仆物品栏中展示的 YSM 模型信息。不存在 YSM 模型时统一使用 {@link #EMPTY}。
 */
public record YsmMaidInfo(boolean isYsmModel, String modelId, String textureId, String name) {
    public static final YsmMaidInfo EMPTY = new YsmMaidInfo(false, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);
}
