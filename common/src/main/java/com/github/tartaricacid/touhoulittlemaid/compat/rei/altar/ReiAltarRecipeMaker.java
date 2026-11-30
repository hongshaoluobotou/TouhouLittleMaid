package com.github.tartaricacid.touhoulittlemaid.compat.rei.altar;

import com.github.tartaricacid.touhoulittlemaid.client.event.ClientAltarRecipes;
import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.util.JERIUtil;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/**
 * 把客户端缓存的祭坛配方转成 REI 展示条目。
 */
public final class ReiAltarRecipeMaker {
    private ReiAltarRecipeMaker() {
    }

    public static void registerAltarRecipes(DisplayRegistry registry) {
        List<RecipeHolder<AltarRecipe>> altarRecipes = ClientAltarRecipes.get();
        JERIUtil.recipeWarpHolder(altarRecipes, (recipeId, inputs, output, powerCost, langKey) -> {
            List<EntryIngredient> inputEntries = inputs.stream()
                    .filter(ingredient -> !ingredient.isEmpty())
                    .map(ReiAltarRecipeMaker::toEntryIngredient)
                    .toList();
            List<EntryIngredient> outputEntries = List.of(EntryIngredient.of(EntryStacks.of(output)));
            registry.add(new ReiAltarRecipeDisplay(recipeId, inputEntries, outputEntries, powerCost, langKey));
        });
    }

    private static EntryIngredient toEntryIngredient(Ingredient ingredient) {
        return EntryIngredient.of(ingredient.items().map(holder -> EntryStacks.of(holder.value())).toList());
    }
}
