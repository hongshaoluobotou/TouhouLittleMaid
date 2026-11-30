package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.api.event.client.OpenPatchouliBookEvent;
import com.github.tartaricacid.touhoulittlemaid.client.gui.mod.PatchouliWarningScreen;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.MaidSideTabButton;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.SideTab;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.AbstractMaidContainer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public class MaidSideTabs<T extends AbstractMaidContainer> {
    private static final int SPACING = 25;

    private final int entityId;
    private final int rightPos;
    private final int topPos;

    public MaidSideTabs(int entityId, int rightPos, int topPos) {
        this.entityId = entityId;
        this.rightPos = rightPos;
        this.topPos = topPos;
    }

    public MaidSideTabButton[] getTabs(AbstractMaidContainerGui<T> screen) {
        // 跳转帕秋莉手册按钮
        MaidSideTabButton taskBook = genSideTabButton(SideTab.TASK_BOOK, (b) -> {
            if (Platform.get().isModLoaded(CompatMods.PATCHOULI)) {
                EntityMaid maid = screen.getMaid();
                if (maid != null) {
                    Platform.get().postEvent(new OpenPatchouliBookEvent(maid, maid.getTask()));
                }
            } else {
                PatchouliWarningScreen.open();
            }
        });

        // 跳转全局配置按钮
        MaidSideTabButton globalConfig = genSideTabButton(SideTab.GLOBAL_CONFIG, (b) -> {
            if (Platform.get().isModLoaded(CompatMods.CLOTH_CONFIG)) {
                // Cloth Config 的配置界面由 NeoForge 客户端注册
                com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get()
                        .openClothConfigScreen();
            } else {
                com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get()
                        .openConfigScreen(ScreenUtil.getScreen());
            }
        });

        return new MaidSideTabButton[]{taskBook, globalConfig};
    }

    private MaidSideTabButton genSideTabButton(SideTab sideTab, Button.OnPress onPressIn) {
        String name = sideTab.name().toLowerCase(Locale.ENGLISH);
        String titleLangKey = String.format("gui.touhou_little_maid.button.%s", name);
        String descLangKey = String.format("gui.touhou_little_maid.button.%s.desc", name);

        return new MaidSideTabButton(rightPos, topPos + sideTab.getIndex() * SPACING, sideTab.getIndex() * SPACING, onPressIn,
                List.of(Component.translatable(titleLangKey), Component.translatable(descLangKey)));
    }
}
