package com.github.tartaricacid.touhoulittlemaid.client.gui.mod;

import com.mojang.blaze3d.Blaze3D;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.StringUtils;

import java.net.URI;

public class PatchouliWarningScreen extends Screen {
    private final String patchouliUrl = "https://www.curseforge.com/minecraft/mc-mods/patchouli";
    private final Screen lastScreen;

    protected PatchouliWarningScreen(Screen lastScreen) {
        super(Component.literal("Patchouli"));
        this.lastScreen = lastScreen;
    }

    public static void open() {
        ScreenUtil.setScreen(new PatchouliWarningScreen(ScreenUtil.getScreen()));
    }

    @Override
    protected void init() {
        LinearLayout layout = LinearLayout.vertical().spacing(10);
        layout.defaultCellSetting().alignHorizontallyCenter();

        Component tips = Component.translatable("gui.touhou_little_maid.patchouli_warning.tips");
        layout.addChild(new MultiLineTextWidget(tips, this.font)
                .setMaxWidth(Math.min(300, this.width - 20))
                .setCentered(true));

        Component download = Component.translatable("gui.touhou_little_maid.patchouli_warning.download");
        layout.addChild(Button.builder(download, button -> openUrl(patchouliUrl)).width(200).build());
        layout.addChild(Button.builder(CommonComponents.GUI_BACK, button -> ScreenUtil.setScreen(this.lastScreen))
                .width(200).build());

        layout.arrangeElements();
        FrameLayout.centerInRectangle(layout, 0, 0, this.width, this.height);
        layout.visitWidgets(this::addRenderableWidget);
    }

    private void openUrl(String url) {
        if (StringUtils.isNotBlank(url) && minecraft != null) {
            ScreenUtil.setScreen(new ConfirmLinkScreen(yes -> {
                if (yes) {
                    Blaze3D.openUri(URI.create(url));
                }
                ScreenUtil.setScreen(this);
            }, URI.create(url), true));
        }
    }
}
