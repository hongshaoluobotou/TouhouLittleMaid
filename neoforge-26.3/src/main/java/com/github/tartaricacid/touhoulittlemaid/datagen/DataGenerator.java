package com.github.tartaricacid.touhoulittlemaid.datagen;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.datagen.tag.*;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
//#if MC>=260400
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
//#endif

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public class DataGenerator {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
    //#if MC>=260400
        event.addProvider((output, lookup) -> new GlobalLootModifier(output, lookup, TouhouLittleMaid.MOD_ID));
        event.addProvider((output, lookup) -> new TagBlock(output, lookup, TouhouLittleMaid.MOD_ID));
        event.addProvider((output, lookup) -> new TagItem(output, lookup, TouhouLittleMaid.MOD_ID));
        event.addProvider(TagEntity::new);
        event.addProvider(TagDamage::new);
        event.addProvider(TagTimeline::new);
        event.addProvider(TagEnchantment::new);
        event.addProvider(TagPaintingVariant::new);
        event.addProvider(DataMapGenerator::new);
    }

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        var registries = event.gatherFor(TouhouLittleMaid.MOD_ID, "minecraft");
        RegistryDataGenerator.register(registries);
        registries
    //#else
        var generator = event.getGenerator();
        var worldRegistries = event.getWorldLookupProvider();
        var reloadableRegistries = event.getReloadableLookupProvider();
        var pack = generator.getPackOutput();

        // World layer registries (enchantments, damage types, painting variants, timelines)
        DatapackBuiltinEntriesProvider datapackProvider = RegistryDataGenerator.create(pack, worldRegistries);
        generator.addProvider(true, datapackProvider);

        // Reloadable layer registries (advancements, loot tables, recipes)
        RegistrySetBuilder reloadableBuilder = new RegistrySetBuilder()
    //#endif
                .add(Registries.ADVANCEMENT, new AdvancementDataGen())
                .add(Registries.LOOT_TABLE, new LootTableProvider(Set.of(),
                        List.of(
                                new LootTableProvider.SubProviderEntry(LootTableGenerator.ChestLootTables::new, LootContextParamSets.CHEST),
                                new LootTableProvider.SubProviderEntry(LootTableGenerator.AdvancementLootTables::new, LootContextParamSets.ADVANCEMENT_REWARD),
                                new LootTableProvider.SubProviderEntry(LootTableGenerator.EntityLootTables::new, LootContextParamSets.ENTITY),
                                new LootTableProvider.SubProviderEntry(LootTableGenerator.BlockLootTables::new, LootContextParamSets.BLOCK)
                        )))
                .add(RecipeGenerator.create());
        //#if MC<260400
        generator.addProvider(true, DatapackBuiltinEntriesProvider.forReloadableLayer(pack, "reloadable",
                worldRegistries, reloadableRegistries, reloadableBuilder, Set.of("minecraft", TouhouLittleMaid.MOD_ID)));

        // Global Loot Modifier
        generator.addProvider(true, new GlobalLootModifier(pack, worldRegistries, TouhouLittleMaid.MOD_ID));

        // Tags
        event.createBlockAndItemTags(
                (output, lookup) -> new TagBlock(output, lookup, TouhouLittleMaid.MOD_ID),
                (output, lookup, blockTags) -> new TagItem(output, lookup, TouhouLittleMaid.MOD_ID)
        );
        generator.addProvider(true, new TagEntity(pack, worldRegistries));

        generator.addProvider(true, new TagDamage(pack, datapackProvider.getRegistryProvider()));
        generator.addProvider(true, new TagTimeline(pack, datapackProvider.getRegistryProvider()));
        generator.addProvider(true, new TagEnchantment(pack, datapackProvider.getRegistryProvider()));
        generator.addProvider(true, new TagPaintingVariant(pack, datapackProvider.getRegistryProvider()));

        generator.addProvider(true, new DataMapGenerator(pack, worldRegistries));
        //#endif
    }
}
