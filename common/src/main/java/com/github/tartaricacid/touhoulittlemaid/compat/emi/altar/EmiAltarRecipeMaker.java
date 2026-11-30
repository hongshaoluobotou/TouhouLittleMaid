package com.github.tartaricacid.touhoulittlemaid.compat.emi.altar;

import com.github.tartaricacid.touhoulittlemaid.client.event.ClientAltarRecipes;
import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.util.JERIUtil;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/**
 * 把客户端缓存的祭坛配方转成 EMI 展示。
 */
public final class EmiAltarRecipeMaker {
    private EmiAltarRecipeMaker() {
    }

    public static void registerAltarRecipes(EmiRegistry registry) {
        List<RecipeHolder<AltarRecipe>> altarRecipes = ClientAltarRecipes.get();
        JERIUtil.recipeWarpHolder(altarRecipes, (recipeId, inputs, output, powerCost, langKey) -> {
            List<EmiIngredient> inputEntries = inputs.stream()
                    .filter(ingredient -> !ingredient.isEmpty())
                    .map(EmiIngredient::of)
                    .toList();
            List<EmiStack> outputs = List.of(EmiStack.of(output));
            registry.addRecipe(new EmiAltarRecipe(recipeId, inputEntries, outputs, powerCost, langKey));
        });
    }
}
