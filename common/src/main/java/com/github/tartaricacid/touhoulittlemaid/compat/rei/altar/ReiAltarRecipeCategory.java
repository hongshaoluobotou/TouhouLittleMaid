package com.github.tartaricacid.touhoulittlemaid.compat.rei.altar;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//#if MC<260400
import net.minecraft.client.renderer.RenderPipelines;
//#else
import net.minecraft.client.gui.GuiPipeline;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 祭坛配方的 REI 分类，布局与 JEI 的 {@code AltarRecipeCategory} 保持一致。
 */
public class ReiAltarRecipeCategory implements DisplayCategory<ReiAltarRecipeDisplay> {
    private static final MutableComponent TITLE = Component.translatable("jei.touhou_little_maid.altar_craft.title");
    private static final Identifier ALTAR_ICON = IdentifierUtil.modLoc("textures/gui/altar_icon.png");
    private static final Identifier POWER_ICON = IdentifierUtil.modLoc("textures/entity/power_point.png");
    private final Renderer icon;

    public ReiAltarRecipeCategory() {
        this.icon = (graphics, bounds, mouseX, mouseY, delta) ->
//#if MC<260400
                graphics.blit(RenderPipelines.GUI_TEXTURED, ALTAR_ICON, bounds.x, bounds.y, 0, 0, 16, 16, 16, 16);
//#else
                graphics.blit(GuiPipeline.TEXTURED, ALTAR_ICON, bounds.x, bounds.y, 0, 0, 16, 16, 16, 16);
//#endif
    }

    @Override
    public CategoryIdentifier<? extends ReiAltarRecipeDisplay> getCategoryIdentifier() {
        return ReiAltarRecipeDisplay.ALTAR;
    }

    @Override
    public Component getTitle() {
        return TITLE;
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayHeight() {
        return 125;
    }

    @Override
    public int getDisplayWidth(ReiAltarRecipeDisplay display) {
        return 160;
    }

    @Override
    public List<Widget> setupDisplay(ReiAltarRecipeDisplay display, Rectangle bounds) {
        int darkGray = 0x555555;
        Font font = Minecraft.getInstance().font;
        Component result = Component.translatable("jei.touhou_little_maid.altar_craft.result",
                Component.translatable(display.getLangKey()));
        int startX = bounds.x;
        int startY = bounds.y + 5;

        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createSlot(new Point(startX + 40, startY + 35)).entries(getInput(display.getInputEntries(), 0)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 40, startY + 55)).entries(getInput(display.getInputEntries(), 1)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 60, startY + 15)).entries(getInput(display.getInputEntries(), 2)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 80, startY + 15)).entries(getInput(display.getInputEntries(), 3)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 100, startY + 35)).entries(getInput(display.getInputEntries(), 4)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 100, startY + 55)).entries(getInput(display.getInputEntries(), 5)).markInput());
        widgets.add(Widgets.createSlot(new Point(startX + 140 - 5, startY + 5)).entries(display.getOutputEntries().get(0)).markOutput());

        widgets.add(Widgets.createTexturedWidget(POWER_ICON, startX + 72, startY + 38, 32, 0, 16, 16, 64, 64));
        widgets.add(Widgets.withTranslate(Widgets.createDrawableWidget((guiGraphics, mouseX, mouseY, v) ->
                guiGraphics.drawString(font, result, 0, 0, darkGray, false)),
                startX + (int) ((bounds.getWidth() - font.width(result)) / 2.0f), startY + 85));

        widgets.add(Widgets.withTranslate(Widgets.createDrawableWidget((guiGraphics, mouseX, mouseY, v) ->
                guiGraphics.drawString(font, String.format("×%.2f", display.getPowerCost()), 0, 0, darkGray, false)),
                startX + 65, startY + 55));

        return widgets;
    }

    private EntryIngredient getInput(List<EntryIngredient> inputs, int index) {
        if (index < inputs.size()) {
            return inputs.get(index);
        }
        return EntryIngredient.empty();
    }
}
