package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 客户端缓存的祭坛配方（加载器无关，供 JEI 等兼容层读取）。
 */
public final class ClientAltarRecipes {
    private static volatile List<RecipeHolder<AltarRecipe>> altarRecipes = Collections.emptyList();

    private ClientAltarRecipes() {
    }

    /**
     * @return 当前缓存的祭坛配方
     */
    public static List<RecipeHolder<AltarRecipe>> get() {
        return altarRecipes;
    }

    /**
     * 写入祭坛配方
     */
    public static void set(java.util.Collection<RecipeHolder<AltarRecipe>> recipes) {
        altarRecipes = new ArrayList<>(recipes);
    }
}
