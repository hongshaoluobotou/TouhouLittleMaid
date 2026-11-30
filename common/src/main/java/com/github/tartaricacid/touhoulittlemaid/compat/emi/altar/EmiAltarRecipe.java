package com.github.tartaricacid.touhoulittlemaid.compat.emi.altar;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * 祭坛配方的 EMI 展示，布局与 JEI/REI 保持一致。
 */
public class EmiAltarRecipe implements EmiRecipe {
    private static final EmiTexture POWER_ICON = new EmiTexture(
            IdentifierUtil.modLoc("textures/entity/power_point.png"), 32, 0, 16, 16, 16, 16, 64, 64);
    private final Identifier id;
    private final List<EmiStack> outputs;
    private final List<EmiIngredient> inputs;
    private final float powerCost;
    private final String langKey;

    public EmiAltarRecipe(Identifier id, List<EmiIngredient> inputs, List<EmiStack> outputs, float powerCost, String langKey) {
        this.id = id;
        this.inputs = inputs;
        this.outputs = outputs;
        this.powerCost = powerCost;
        this.langKey = langKey;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return EmiAltarRecipeCategory.ALTAR;
    }

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return 160;
    }

    @Override
    public int getDisplayHeight() {
        return 125;
    }

    @Override
    public boolean supportsRecipeTree() {
        return true;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int darkGray = 0x555555;
        Font font = Minecraft.getInstance().font;
        Component result = Component.translatable("jei.touhou_little_maid.altar_craft.result",
                Component.translatable(this.langKey));

        widgets.addSlot(getInput(inputs, 0), 40, 35);
        widgets.addSlot(getInput(inputs, 1), 40, 55);
        widgets.addSlot(getInput(inputs, 2), 60, 15);
        widgets.addSlot(getInput(inputs, 3), 80, 15);
        widgets.addSlot(getInput(inputs, 4), 100, 35);
        widgets.addSlot(getInput(inputs, 5), 100, 55);
        widgets.addSlot(outputs.getFirst(), 140, 5);

        widgets.addTexture(POWER_ICON, 72, 38);
        widgets.addText(result, (int) ((widgets.getWidth() - font.width(result)) / 2.0f), 85, darkGray, false);
        widgets.addText(Component.literal(String.format("×%.2f", powerCost)), 65, 55, darkGray, false);
    }

    private EmiIngredient getInput(List<EmiIngredient> inputs, int index) {
        if (index < inputs.size()) {
            return inputs.get(index);
        }
        return EmiStack.EMPTY;
    }
}
