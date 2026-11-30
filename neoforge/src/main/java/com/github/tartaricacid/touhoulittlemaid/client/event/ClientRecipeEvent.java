package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.init.InitRecipes;
import com.google.common.collect.Lists;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import java.util.List;

/**
 * NeoForge 端的祭坛配方缓存，逻辑位于公共的 {@code com.github...event.ClientRecipeEvent} 常量。
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = TouhouLittleMaid.MOD_ID)
public class ClientRecipeEvent {
    @SubscribeEvent
    public static void onRecipeReceived(RecipesReceivedEvent event) {
        List<RecipeHolder<AltarRecipe>> recipes = Lists.newArrayList(
                event.getRecipeMap().byType(InitRecipes.ALTAR_RECIPE.get()));
        com.github.tartaricacid.touhoulittlemaid.client.event.ClientAltarRecipes.set(recipes);
    }
}
