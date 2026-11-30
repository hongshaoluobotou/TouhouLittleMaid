package com.github.tartaricacid.touhoulittlemaid.compat.emi.altar;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import net.minecraft.resources.Identifier;

/**
 * 用来渲染祭坛图标
 */
public final class EmiAltarRecipeCategory {
    public static final Identifier ID = IdentifierUtil.modLoc("altar");
    private static final Identifier ALTAR_ICON = IdentifierUtil.modLoc("textures/gui/altar_icon.png");

    public static final EmiRecipeCategory ALTAR = new EmiRecipeCategory(
            ID, new EmiTexture(ALTAR_ICON, 0, 0, 16, 16, 16, 16, 16, 16));

    private EmiAltarRecipeCategory() {
    }
}
