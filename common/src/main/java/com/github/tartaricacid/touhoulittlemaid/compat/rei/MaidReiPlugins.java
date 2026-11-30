package com.github.tartaricacid.touhoulittlemaid.compat.rei;

import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.AbstractMaidContainerGui;
import com.github.tartaricacid.touhoulittlemaid.compat.rei.altar.ReiAltarRecipeCategory;
import com.github.tartaricacid.touhoulittlemaid.compat.rei.altar.ReiAltarRecipeDisplay;
import com.github.tartaricacid.touhoulittlemaid.compat.rei.altar.ReiAltarRecipeMaker;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.CollapsibleEntryRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZonesProvider;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * REI 兼容的共享注册逻辑（加载器无关）。
 *
 * <p>两端的插件入口类只负责实现 {@code REIClientPlugin} 并把回调转发到这里：
 * NeoForge 用 {@code @REIPluginClient} 注解发现，Fabric 用 {@code rei_client} entrypoint 发现。
 *
 * <p>26.3 已移除合成台/熔炉背包容器，因此不再注册对应的 transfer handler 与点击区域。
 */
public final class MaidReiPlugins {
    private MaidReiPlugins() {
    }

    public static void registerCollapsibleEntries(CollapsibleEntryRegistry registry) {
        List<Item> groupItems = new ArrayList<>();
        groupItems.add(InitItems.GARAGE_KIT.get());
        groupItems.add(InitItems.CHAIR.get());
        for (Item item : groupItems) {
            Identifier groupId = BuiltInRegistries.ITEM.getKey(item);
            registry.group(groupId, item.getName(item.getDefaultInstance()), VanillaEntryTypes.ITEM,
                    entryStack -> entryStack.getValue().is(item));
        }
    }

    public static void registerCategories(CategoryRegistry registry) {
        registry.add(new ReiAltarRecipeCategory());
        registry.addWorkstations(ReiAltarRecipeDisplay.ALTAR,
                EntryStacks.of(InitItems.SANAE_GOHEI.get()), EntryStacks.of(InitItems.HAKUREI_GOHEI.get()));
    }

    public static void registerDisplays(DisplayRegistry registry) {
        ReiAltarRecipeMaker.registerAltarRecipes(registry);
        registerInfoDisplay(registry);
    }

    public static void registerExclusionZones(ExclusionZones zones) {
        zones.register(AbstractMaidContainerGui.class, (ExclusionZonesProvider<AbstractMaidContainerGui<?>>) screen -> {
            List<Rectangle> rectangles = new ArrayList<>();
            for (Rect2i rect : screen.getExclusionArea()) {
                rectangles.add(new Rectangle(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight()));
            }
            return rectangles;
        });
    }

    private static void registerInfoDisplay(DisplayRegistry registry) {
        Item item = InitItems.GARAGE_KIT.get();
        registry.add(DefaultInformationDisplay.createFromEntry(EntryStacks.of(item), item.getName(item.getDefaultInstance()))
                .line(Component.translatable("jei.touhou_little_maid.garage_kit.info")));
    }
}
