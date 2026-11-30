package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.client.event.ClientAltarRecipes;
import com.github.tartaricacid.touhoulittlemaid.init.InitRecipes;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;

/**
 * Fabric 端的配方同步事件。
 */
public final class FabricRecipeSync {
    private FabricRecipeSync() {
    }

    /**
     * 注册配方同步回调，缓存祭坛配方
     */
    public static void register() {
        ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) ->
                ClientAltarRecipes.set(recipes.getAllOfType(InitRecipes.ALTAR_RECIPE.get())));
    }
}
