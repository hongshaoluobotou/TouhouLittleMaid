package com.github.tartaricacid.touhoulittlemaid.client.gui.item;

import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.SendNameTagPackage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
//#if MC<260400
import net.minecraft.client.renderer.RenderPipelines;
//#else
import net.minecraft.client.gui.GuiPipeline;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.StringUtils;

public class NameTagGui extends Screen {
    final Identifier CONFIRM_SPRITE = Identifier.withDefaultNamespace("container/beacon/confirm");
    final Identifier CANCEL_SPRITE = Identifier.withDefaultNamespace("container/beacon/cancel");
    private final EntityMaid maid;
    private EditBox textField;
    private Button alwaysShowButton;
    private boolean alwaysShow = false;

    public NameTagGui(EntityMaid maid) {
        super(Component.empty());
        this.maid = maid;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int middleX = this.width / 2;
        int middleY = this.height / 2;
        textField = new EditBox(net.minecraft.client.Minecraft.getInstance().font, middleX - 99, middleY - 26, 176, 20,
                Component.translatable("gui.touhou_little_maid.name_tag.edit_box"));
        this.addWidget(this.textField);
        this.setInitialFocus(this.textField);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), this::sendDoneMessage)
                .pos(middleX - 100, middleY).size(98, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .pos(middleX + 2, middleY).size(98, 20).build());
        alwaysShowButton = Button.builder(Component.empty(), b -> alwaysShow = !alwaysShow)
                .pos(middleX + 80, middleY - 26).size(20, 20).build();
        addRenderableWidget(alwaysShowButton);
    }

    @Override
    public void resize(int width, int height) {
        String value = this.textField.getValue();
        super.resize(width, height);
        this.textField.setValue(value);
    }

    @Override
//#if MC<260400
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
//#else
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
//#endif
        int middleX = this.width / 2;
        int middleY = this.height / 2;
//#if MC<260400
        textField.extractRenderState(graphics, mouseX, mouseY, partialTicks);
//#else
        textField.extractRenderState(graphics);
//#endif
        for (Renderable renderable : this.renderables) {
//#if MC<260400
            renderable.extractRenderState(graphics, mouseX, mouseY, partialTicks);
//#else
            renderable.extractRenderState(graphics);
//#endif
        }
        if (!alwaysShow) {
//#if MC<260400
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CANCEL_SPRITE, middleX + 82, middleY - 26, 18, 18);
//#else
            graphics.blitSprite(GuiPipeline.TEXTURED, CANCEL_SPRITE, middleX + 82, middleY - 26, 18, 18);
//#endif
        } else {
//#if MC<260400
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CONFIRM_SPRITE, middleX + 82, middleY - 26, 18, 18);
//#else
            graphics.blitSprite(GuiPipeline.TEXTURED, CONFIRM_SPRITE, middleX + 82, middleY - 26, 18, 18);
//#endif
        }
        if (alwaysShowButton.isHovered()) {
            graphics.setTooltipForNextFrame(font, Component.translatable("gui.touhou_little_maid.tag.always_show"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.textField.mouseClicked(event, doubleClick)) {
            this.setFocused(this.textField);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void insertText(String text, boolean overwrite) {
        if (overwrite) {
            this.textField.setValue(text);
        } else {
            this.textField.insertText(text);
        }
    }

    private void sendDoneMessage(Button button) {
        if (StringUtils.isNotBlank(textField.getValue())) {
            NetworkHandler.sendToServer(new SendNameTagPackage(maid.getId(), textField.getValue(), alwaysShow));
        }
        this.onClose();
    }
}
