package com.github.tartaricacid.touhoulittlemaid.compat.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.CollapsibleEntryRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.forge.REIPluginClient;

/**
 * REI 客户端插件入口（NeoForge）。
 *
 * <p>REI 在 NeoForge 端通过 {@link REIPluginClient} 注解扫描插件类，注册逻辑统一在
 * {@link MaidReiPlugins} 中实现，Fabric 端入口见 {@code fabric/compat/rei/MaidREIClientPlugin}。
 */
@REIPluginClient
public class MaidREIClientPlugin implements REIClientPlugin {
    @Override
    public void registerCollapsibleEntries(CollapsibleEntryRegistry registry) {
        MaidReiPlugins.registerCollapsibleEntries(registry);
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        MaidReiPlugins.registerCategories(registry);
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        MaidReiPlugins.registerDisplays(registry);
    }

    @Override
    public void registerExclusionZones(ExclusionZones zones) {
        MaidReiPlugins.registerExclusionZones(zones);
    }
}
