package com.github.tartaricacid.touhoulittlemaid.client.gui.item;

import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.PicnicBasketContainer;
import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class PicnicBasketContainerScreen extends AbstractContainerScreen<PicnicBasketContainer> {
    private static final Identifier CONTAINER_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public PicnicBasketContainerScreen(PicnicBasketContainer container, Inventory inv, Component titleIn) {
        super(container, inv, titleIn, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

//#if MC<260400
    @Override
//#if MC<260400
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
//#else
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
//#endif
//#if MC<260400
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
//#else
        super.extractRenderState(guiGraphics);
//#endif
        this.extractTooltip(guiGraphics, mouseX, mouseY);
    }
//#endif

    @Override
//#if MC<260400
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float a) {
//#else
    public void extractContents(GuiGraphicsExtractor guiGraphics) {
//#endif
        int middleX = (this.width - this.imageWidth) / 2;
        int middleY = (this.height - this.imageHeight) / 2;
        GuiTools.guiBlit(guiGraphics, CONTAINER_BACKGROUND, middleX, middleY, 0, 0, this.imageWidth, 35);
        GuiTools.guiBlit(guiGraphics, CONTAINER_BACKGROUND, middleX, middleY + 35, 0, 126, this.imageWidth, 96);
//#if MC<260400
        super.extractContents(guiGraphics, mouseX, mouseY, a);
//#else
        super.extractContents(guiGraphics);
//#endif
    }

    @Override
//#if MC<260400
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
//#else
    protected void extractLabels(GuiGraphicsExtractor graphics) {
//#endif
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xff404040, false);
    }
}
