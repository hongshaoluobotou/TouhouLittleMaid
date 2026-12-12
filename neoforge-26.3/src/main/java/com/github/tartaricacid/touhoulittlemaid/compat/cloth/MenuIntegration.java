package com.github.tartaricacid.touhoulittlemaid.compat.cloth;

import com.github.tartaricacid.touhoulittlemaid.api.event.client.AddClothConfigEvent;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * NeoForge 端的 Cloth Config 配置菜单入口。
 *
 * <p>菜单条目定义已下沉到 {@link CommonMenuIntegration}（跨加载器共用），这里只负责：
 * <ul>
 *     <li>通过旧版 {@link AddClothConfigEvent} 让其它 NeoForge 兼容模组追加额外条目；</li>
 *     <li>实现 Mod Menu / mods 页的配置屏工厂 {@link #registerModsPage(ModContainer)}。</li>
 * </ul>
 */
public class MenuIntegration {
    public static ConfigBuilder getConfigBuilder() {
        return CommonMenuIntegration.buildConfigBuilder((root, entryBuilder) ->
                Platform.get().postEvent(new AddClothConfigEvent(root, entryBuilder)));
    }

    public static void registerModsPage(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (container, parent) ->
                getConfigBuilder().setParentScreen(parent).build());
    }
}
