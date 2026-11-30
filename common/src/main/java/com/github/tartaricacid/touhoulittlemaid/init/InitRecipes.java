package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipeSerializer;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 配方相关注册。
 */
public final class InitRecipes {
    public static final RegistryObject<RecipeBookCategory> ALTAR_RECIPE_CATEGORY =
            InitHelper.register(Platform.get().getRegistries().recipeBookCategories(), "altar",
                    id -> new RecipeBookCategory());

    public static final RegistryObject<RecipeSerializer<AltarRecipe>> ALTAR_RECIPE_SERIALIZER =
            cast(InitHelper.register(Platform.get().getRegistries().recipeSerializers(), "altar",
                    id -> AltarRecipeSerializer.SERIALIZER));

    public static final RegistryObject<RecipeType<AltarRecipe>> ALTAR_RECIPE =
            cast(InitHelper.register(Platform.get().getRegistries().recipeTypes(), "altar",
                    id -> new RecipeType<AltarRecipe>() {
                        @Override
                        public String toString() {
                            return Identifier.fromNamespaceAndPath(
                                    com.github.tartaricacid.touhoulittlemaid.ModInfo.MOD_ID, "altar_recipe").toString();
                        }
                    }));

    private InitRecipes() {
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object object) {
        return (T) object;
    }
}
