package com.github.tartaricacid.touhoulittlemaid.datagen;

import com.github.tartaricacid.touhoulittlemaid.datagen.builder.AltarRecipeBuilder;
import com.github.tartaricacid.touhoulittlemaid.datagen.tag.MaidItemTags;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.EntityTypeUtil;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;

import java.util.Set;

public class RecipeGenerator extends RecipeProvider {
    //#if MC>=260400
    private static final TagKey<Item> OBSIDIANS = Tags.BlockItems.OBSIDIANS.item();
    private static final TagKey<Item> CHESTS_WOODEN = Tags.BlockItems.CHESTS_WOODEN.item();
    private static final TagKey<Item> GLASS_PANES = Tags.BlockItems.GLASS_PANES.item();
    //#else
    private static final TagKey<Item> OBSIDIANS = Tags.Items.OBSIDIANS;
    private static final TagKey<Item> CHESTS_WOODEN = Tags.Items.CHESTS_WOODEN;
    private static final TagKey<Item> GLASS_PANES = Tags.Items.GLASS_PANES;
    //#endif

    public RecipeGenerator(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @SuppressWarnings("all")
    @Override
    protected void buildRecipes() {
        RecipeOutput recipeOutput = this.output;
        AltarRecipeBuilder.shapeless(items, InitItems.BOOKSHELF.get())
                .power(0.1F)
                .requires(4, ItemTags.PLANKS)
                .requires(Items.BOOK)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.BROOM.get())
                .power(0.2F)
                .requires(3, Items.HAY_BLOCK)
                .requires(2, Tags.Items.RODS_WOODEN)
                .requires(Items.ENDER_EYE)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.CAMERA.get())
                .power(0.2F)
                .requires(4, Items.QUARTZ_BLOCK)
                .requires(2, OBSIDIANS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.CHISEL.get())
                .power(0.2F)
                .requires(2, Tags.Items.RODS_WOODEN)
                .requires(2, Tags.Items.INGOTS_IRON)
                .requires(Tags.Items.DYES_YELLOW)
                .requires(Tags.Items.DYES_RED)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.COMPUTER.get())
                .power(0.1F)
                .requires(3, ItemTags.PLANKS)
                .requires(Items.NOTE_BLOCK)
                .requires(Items.LEVER)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.DROWN_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_LIME)
                .requires(4, ItemTags.FISHES)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.EXPLOSION_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_ORANGE)
                .requires(4, OBSIDIANS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.EXTINGUISHER.get())
                .power(0.2F)
                .requires(4, Items.CLAY_BALL)
                .requires(Tags.Items.DYES_ORANGE)
                .requires(Tags.Items.DYES_RED)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.FALL_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_YELLOW)
                .requires(4, Tags.Items.FEATHERS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.FIRE_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_RED)
                .requires(4, Items.BLAZE_POWDER)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.GOMOKU.get())
                .power(0.1F)
                .requires(3, ItemTags.PLANKS)
                .requires(Tags.Items.DYES_BLACK)
                .requires(Tags.Items.DYES_WHITE)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.CCHESS.get())
                .power(0.1F)
                .requires(3, ItemTags.PLANKS)
                .requires(Tags.Items.DYES_BLACK)
                .requires(Tags.Items.DYES_RED)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.WCHESS.get())
                .power(0.1F)
                .requires(3, ItemTags.PLANKS)
                .requires(Tags.Items.DYES_BLACK)
                .requires(Tags.Items.DYES_WHITE)
                .requires(Tags.Items.GEMS_EMERALD)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.HAKUREI_GOHEI.get())
                .power(0.15F)
                .requires(3, Tags.Items.RODS_WOODEN)
                .requires(3, Items.PAPER)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.ITEM_MAGNET_BAUBLE.get())
                .power(0.2F)
                .requires(3, Tags.Items.DUSTS_REDSTONE)
                .requires(3, Tags.Items.INGOTS_IRON)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.KAPPA_COMPASS.get())
                .power(0.1F)
                .requires(3, OBSIDIANS)
                .requires(Tags.Items.DYES_CYAN)
                .requires(2, Tags.Items.DUSTS_REDSTONE)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.KEYBOARD.get())
                .power(0.1F)
                .requires(4, ItemTags.PLANKS)
                .requires(Items.NOTE_BLOCK)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MAGIC_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_CYAN)
                .requires(4, Items.SUGAR)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_BACKPACK_BIG.get())
                .power(0.3F)
                .requires(4, Items.WOOL.gray())
                .requires(Tags.Items.GEMS_DIAMOND)
                .requires(Items.WOOL.gray())
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_BACKPACK_MIDDLE.get())
                .power(0.2F)
                .requires(4, Items.WOOL.pink())
                .requires(Tags.Items.INGOTS_GOLD)
                .requires(Items.WOOL.pink())
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_BACKPACK_SMALL.get())
                .power(0.1F)
                .requires(4, Items.WOOL.red())
                .requires(Tags.Items.INGOTS_IRON)
                .requires(Items.WOOL.red())
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_BEACON.get())
                .power(0.2F)
                .requires(ItemTags.PLANKS)
                .requires(Tags.Items.DYES_RED)
                .requires(ItemTags.PLANKS)
                .requires(OBSIDIANS)
                .requires(Tags.Items.GEMS_DIAMOND)
                .requires(OBSIDIANS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.PINK_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.pink())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.WHITE_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.white())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.BLACK_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.black())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.YELLOW_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.yellow())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.BLUE_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.blue())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.GREEN_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.green())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.PURPLE_MAID_BED.get())
                .power(0.2F)
                .requires(Items.WOOL.purple())
                .requires(ItemTags.PLANKS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.MUTE_BAUBLE.get())
                .power(0.2F)
                .requires(ItemTags.WOOL)
                .requires(Items.CLAY_BALL)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.NIMBLE_FABRIC.get())
                .power(0.2F)
                .requires(Tags.Items.ENDER_PEARLS)
                .requires(ItemTags.WOOL)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.PICNIC_BASKET.get())
                .power(0.2F)
                .requires(CHESTS_WOODEN)
                .requires(4, Items.BAMBOO)
                .requires(ItemTags.WOOL_CARPETS)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.PROJECTILE_PROTECT_BAUBLE.get())
                .power(0.2F)
                .requires(Tags.Items.CROPS_NETHER_WART)
                .requires(Tags.Items.DYES_BLUE)
                .requires(4, Items.SHIELD)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.RED_FOX_SCROLL.get())
                .power(0.1F)
                .requires(4, Items.PAPER)
                .requires(Tags.Items.DYES_RED)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.SANAE_GOHEI.get())
                .power(0.15F)
                .requires(4, Tags.Items.RODS_WOODEN)
                .requires(2, Items.PAPER)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.SCARECROW.get())
                .power(0.2F)
                .requires(2, Items.HAY_BLOCK)
                .requires(2, Items.GRANITE)
                .requires(2, Tags.Items.DUSTS_REDSTONE)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.TRUMPET.get())
                .power(0.2F)
                .requires(2, Tags.Items.INGOTS_GOLD)
                .requires(3, Tags.Items.INGOTS_IRON)
                .requires(Items.NOTE_BLOCK)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.ULTRAMARINE_ORB_ELIXIR.get())
                .power(0.3F)
                .requires(Tags.Items.GEMS_EMERALD)
                .requires(Tags.Items.ENDER_PEARLS)
                .requires(4, Tags.Items.DYES_CYAN)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.WHITE_FOX_SCROLL.get())
                .power(0.1F)
                .requires(4, Items.PAPER)
                .requires(Tags.Items.DYES_WHITE)
                .requires(Tags.Items.GEMS_DIAMOND)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.WIRELESS_IO.get())
                .power(0.2F)
                .requires(Tags.Items.ENDER_PEARLS)
                .requires(CHESTS_WOODEN)
                .requires(Items.HOPPER)
                .save(recipeOutput);

        AltarRecipeBuilder.shapeless(items, InitItems.SERVANT_BELL.get())
                .power(0.2F)
                .requires(2, Tags.Items.INGOTS_GOLD)
                .requires(2, Tags.Items.NUGGETS_GOLD)
                .requires(2, Tags.Items.RODS_WOODEN)
                .save(recipeOutput);

        // TODO 生成普通实体的配方，需要一个更加可视化的物品占位符

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_SPAWN_EGG.get())
                .power(0.5F)
                .requires(InitItems.FILM.get())
                .requires(Tags.Items.GEMS_LAPIS)
                .requires(Tags.Items.INGOTS_GOLD)
                .requires(Tags.Items.DUSTS_REDSTONE)
                .requires(Tags.Items.INGOTS_IRON)
                .requires(Items.COAL)
                .entity(EntityMaid.ENTITY_ID)
                .langKey("jei.touhou_little_maid.altar_craft.reborn_maid.result")
                .save(recipeOutput, "reborn_maid");

        AltarRecipeBuilder.shapeless(items, InitItems.MAID_SPAWN_EGG.get())
                .power(0.5F)
                .requires(Tags.Items.GEMS_DIAMOND)
                .requires(Tags.Items.GEMS_LAPIS)
                .requires(Tags.Items.INGOTS_GOLD)
                .requires(Tags.Items.DUSTS_REDSTONE)
                .requires(Tags.Items.INGOTS_IRON)
                .requires(Items.COAL)
                .entity(EntityType.getKey(InitEntities.BOX.get()))
                .langKey("jei.touhou_little_maid.altar_craft.spawn_box.result")
                .save(recipeOutput, "spawn_box");

        AltarRecipeBuilder.shapeless(items, Items.LIGHT)
                .power(0.2F)
                .requires(3, Tags.Items.GUNPOWDERS)
                .requires(3, Items.BLAZE_POWDER)
                .entity(EntityType.getKey(EntityTypeUtil.lightningBolt()))
                .langKey("jei.touhou_little_maid.altar_craft.spawn_lightning_bolt.result")
                .save(recipeOutput, "spawn_lightning_bolt");

        AltarRecipeBuilder.shapeless(items, InitItems.SNACK_CABINET.get())
                .power(0.1F)
                .requires(3, ItemTags.PLANKS)
                .requires(2, GLASS_PANES)
                .requires(Items.BARREL)
                .save(recipeOutput);

        this.shaped(RecipeCategory.MISC, InitItems.HAKUREI_GOHEI.get())
                .pattern("  D")
                .pattern(" SP")
                .pattern("S P")
                .define('S', Tags.Items.RODS_WOODEN)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('P', Items.PAPER)
                .unlockedBy(getHasName(Items.DIAMOND), has(Tags.Items.GEMS_DIAMOND))
                .save(recipeOutput);

        this.shaped(RecipeCategory.MISC, InitItems.SANAE_GOHEI.get())
                .pattern(" PD")
                .pattern(" SP")
                .pattern("S  ")
                .define('S', Tags.Items.RODS_WOODEN)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('P', Items.PAPER)
                .unlockedBy(getHasName(Items.DIAMOND), has(Tags.Items.GEMS_DIAMOND))
                .save(recipeOutput);

//        ModLoadedCondition modLoadedCondition = new ModLoadedCondition(CompatRegistry.PATCHOULI);
//        ItemStack patchouliBook = new ItemStack(PatchouliItems.BOOK);
//        patchouliBook.set(PatchouliDataComponents.BOOK, InitItems.MEMORIZABLE_GENSOKYO_LOCATION.get());
//        this.shapeless(RecipeCategory.MISC, patchouliBook)
//                .requires(Tags.Items.DYES_WHITE)
//                .requires(Tags.Items.DYES_RED)
//                .requires(Items.BOOK)
//                .unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
//                .save(recipeOutput.withConditions(modLoadedCondition), InitItems.MEMORIZABLE_GENSOKYO_LOCATION.get());

        this.shaped(RecipeCategory.MISC, InitItems.CHAIR.get())
                .pattern("   ")
                .pattern("WWW")
                .pattern("IPI")
                .define('W', ItemTags.WOOL)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_wool", has(ItemTags.WOOL))
                .save(recipeOutput);

        this.shaped(RecipeCategory.MISC, InitItems.CHAIR_SHOW.get())
                .pattern(" R ")
                .pattern("WWW")
                .pattern("IPI")
                .define('W', ItemTags.WOOL)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('P', ItemTags.PLANKS)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy(getHasName(Items.REDSTONE), has(Tags.Items.DUSTS_REDSTONE))
                .save(recipeOutput);

        this.shapeless(RecipeCategory.MISC, InitItems.ENTITY_ID_COPY.get())
                .requires(Tags.Items.LEATHERS)
                .requires(Items.PAPER)
                .unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
                .save(recipeOutput);

        // 女仆床染色配方
        this.shapeless(RecipeCategory.MISC, InitItems.PINK_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_PINK)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("pink_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.WHITE_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_WHITE)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("white_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.BLACK_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_BLACK)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("black_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.YELLOW_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_YELLOW)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("yellow_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.BLUE_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_BLUE)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("blue_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.GREEN_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_GREEN)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("green_maid_bed_from_dye"));

        this.shapeless(RecipeCategory.MISC, InitItems.PURPLE_MAID_BED.get())
                .requires(MaidItemTags.MAID_BED)
                .requires(Tags.Items.DYES_PURPLE)
                .unlockedBy("has_maid_bed", has(MaidItemTags.MAID_BED))
                .save(recipeOutput, id("purple_maid_bed_from_dye"));
    }

    private static String id(String path) {
        return IdentifierUtil.modLoc(path).toString();
    }

    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(MultiRegistryBootstrap.BootstrapGetter registries) {
                new RecipeGenerator(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }
}
