package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public final class JERIUtil {
    public static void recipeWarpHolder(List<RecipeHolder<AltarRecipe>> altarRecipes, AltarRecipeMaker maker) {
        for (RecipeHolder<AltarRecipe> holder : altarRecipes) {
            recipeMaker(maker, holder.id().identifier(), holder.value());
        }
    }

    public static void recipeWarp(List<RecipeHolder<AltarRecipe>> altarRecipes, AltarRecipeMaker maker) {
        for (RecipeHolder<AltarRecipe> holder : altarRecipes) {
            recipeMaker(maker, holder.id().identifier(), holder.value());
        }
    }

    private static void recipeMaker(AltarRecipeMaker maker, Identifier recipeId, AltarRecipe altarRecipe) {
        // 26.3 的祭坛配方固定带 result（ItemStackTemplate），实体召唤的展示物品也走 result，
        // 因此不再需要 1.21 的 ENTITY_PLACEHOLDER 占位替换。
        NonNullList<Ingredient> inputs = NonNullList.create();
        inputs.addAll(altarRecipe.getIngredients());
        maker.accept(recipeId, inputs, altarRecipe.getResult().create(),
                altarRecipe.getPower(), altarRecipe.getLangKey());
    }

    public interface AltarRecipeMaker {
        void accept(Identifier recipeId, NonNullList<Ingredient> inputs, ItemStack output, float powerCost, String langKey);
    }
}
