package com.github.tartaricacid.touhoulittlemaid.compat.patchouli;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.event.ClientAltarRecipes;
import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBox;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import java.util.Locale;
import java.util.stream.Collectors;

public class AltarRecipeComponent implements IComponentProcessor {
    private static final Identifier ITEM_ENTITY = Identifier.fromNamespaceAndPath("minecraft", "item");
    private @Nullable AltarRecipe recipe;

    @Override
    public boolean allowRender(String group) {
        if (recipe == null) {
            return false;
        }
        return switch (group) {
            case "output_item" -> ITEM_ENTITY.equals(recipe.getEntityType());
            case "output_entity" -> !ITEM_ENTITY.equals(recipe.getEntityType());
            default -> true;
        };
    }

    @Override
    public void setup(Level level, IVariableProvider variables) {
        Identifier recipeId = Identifier.tryParse(variables.get("recipe_id", level.registryAccess()).asString());
        recipe = ClientAltarRecipes.get().stream()
                .filter(holder -> holder.id().identifier().equals(recipeId))
                .map(holder -> holder.value()).findFirst().orElse(null);
        if (recipe == null) {
            TouhouLittleMaid.LOGGER.warn("Patchouli altar recipe not found: {}", recipeId);
        }
    }

    @Override
    public @Nullable IVariable process(Level level, String key) {
        if (recipe == null) {
            return null;
        }
        if (key.startsWith("input")) {
            int index;
            try {
                index = Integer.parseInt(key.substring("input".length())) - 1;
            } catch (NumberFormatException e) {
                return null;
            }
            if (index < 0 || index >= recipe.getIngredients().size()) {
                return IVariable.from(ItemStack.EMPTY, level.registryAccess());
            }
            String items = recipe.getIngredients().get(index).items()
                    .map(holder -> holder.getRegisteredName()).collect(Collectors.joining(","));
            return items.isEmpty() ? IVariable.from(ItemStack.EMPTY, level.registryAccess())
                    : IVariable.wrap(items, level.registryAccess());
        }
        return switch (key) {
            case "power_cost" -> IVariable.wrap(String.format(Locale.ROOT, "x%.2f", recipe.getPower()), level.registryAccess());
            case "output_item" -> IVariable.from(recipe.getResult().create(), level.registryAccess());
            case "output_desc" -> IVariable.wrap(I18n.get(recipe.getLangKey()), level.registryAccess());
            case "output_entity" -> {
                Identifier entityId = recipe.getEntityType();
                yield IVariable.wrap((EntityBox.ENTITY_ID.equals(entityId) ? EntityMaid.ENTITY_ID : entityId).toString(),
                        level.registryAccess());
            }
            default -> null;
        };
    }
}
