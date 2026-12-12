package com.github.tartaricacid.touhoulittlemaid.fabric.compat.rei;

import com.github.tartaricacid.touhoulittlemaid.compat.rei.MaidReiPlugins;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.CollapsibleEntryRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;

/**
 * REI 客户端插件入口（Fabric）。
 *
 * <p>通过 {@code fabric.mod.json} 的 {@code rei_client} entrypoint 发现，
 * 注册逻辑与 NeoForge 端共用 {@link MaidReiPlugins}。
 */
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
