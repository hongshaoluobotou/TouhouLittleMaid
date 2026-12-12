package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.item.*;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;

public final class InitItems {
    private InitItems() {
    }

    private static RegistryObject<Item> register(String name, java.util.function.Function<Identifier, ? extends Item> factory) {
        return InitHelper.register(BuiltInRegistries.ITEM, name, id -> factory.apply(id));
    }

    // 生物蛋
    public static final RegistryObject<Item> MAID_SPAWN_EGG = register("maid_spawn_egg", id -> new SpawnEggItem(
//#if MC<260400
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(EntityMaid.TYPE))
//#else
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawns(EntityMaid.TYPE))
//#endif
    );
    public static final RegistryObject<Item> FAIRY_SPAWN_EGG = register("fairy_spawn_egg", id -> new SpawnEggItem(
//#if MC<260400
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(EntityFairy.TYPE))
//#else
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawns(EntityFairy.TYPE))
//#endif
    );

    // 女仆背包
    public static final RegistryObject<Item> MAID_BACKPACK_SMALL = register("maid_backpack_small", ItemMaidBackpack::new);
    public static final RegistryObject<Item> MAID_BACKPACK_MIDDLE = register("maid_backpack_middle", ItemMaidBackpack::new);
    public static final RegistryObject<Item> MAID_BACKPACK_BIG = register("maid_backpack_big", ItemMaidBackpack::new);

    // 御币
    public static final RegistryObject<Item> HAKUREI_GOHEI = register("hakurei_gohei", ItemGohei::new);
    public static final RegistryObject<Item> SANAE_GOHEI = register("sanae_gohei", ItemGohei::new);

    // 有耐久的女仆饰品
    public static final RegistryObject<Item> EXPLOSION_PROTECT_BAUBLE = register("explosion_protect_bauble", id -> new ItemDamageableBauble(id, 32));
    public static final RegistryObject<Item> FIRE_PROTECT_BAUBLE = register("fire_protect_bauble", id -> new ItemDamageableBauble(id, 128));
    public static final RegistryObject<Item> PROJECTILE_PROTECT_BAUBLE = register("projectile_protect_bauble", id -> new ItemDamageableBauble(id, 64));
    public static final RegistryObject<Item> MAGIC_PROTECT_BAUBLE = register("magic_protect_bauble", id -> new ItemDamageableBauble(id, 128));
    public static final RegistryObject<Item> FALL_PROTECT_BAUBLE = register("fall_protect_bauble", id -> new ItemDamageableBauble(id, 32));
    public static final RegistryObject<Item> DROWN_PROTECT_BAUBLE = register("drown_protect_bauble", id -> new ItemDamageableBauble(id, 64));

    // 特殊饰品
    public static final RegistryObject<Item> ULTRAMARINE_ORB_ELIXIR = register("ultramarine_orb_elixir", id -> new ItemDamageableBauble(id, 6));
    public static final RegistryObject<Item> NIMBLE_FABRIC = register("nimble_fabric", id -> new ItemDamageableBauble(id, 64));

    // 无耐久的女仆饰品
    public static final RegistryObject<Item> ITEM_MAGNET_BAUBLE = register("item_magnet_bauble", ItemNormalBauble::new);
    public static final RegistryObject<Item> MUTE_BAUBLE = register("mute_bauble", ItemNormalBauble::new);

    // 女仆存储道具
    public static final RegistryObject<Item> SMART_SLAB_INIT = register("smart_slab_init", id -> new ItemSmartSlab(id, ItemSmartSlab.Type.INIT));
    public static final RegistryObject<Item> SMART_SLAB_EMPTY = register("smart_slab_empty", id -> new ItemSmartSlab(id, ItemSmartSlab.Type.EMPTY));
    public static final RegistryObject<Item> SMART_SLAB_HAS_MAID = register("smart_slab_has_maid", id -> new ItemSmartSlab(id, ItemSmartSlab.Type.HAS_MAID));

    // 相机、照片与胶片
    public static final RegistryObject<Item> CAMERA = register("camera", ItemCamera::new);
    public static final RegistryObject<Item> PHOTO = register("photo", ItemPhoto::new);
    public static final RegistryObject<Item> FILM = register("film", ItemFilm::new);

    // 寻回道具
    public static final RegistryObject<Item> RED_FOX_SCROLL = register("red_fox_scroll", ItemFoxScroll::new);
    public static final RegistryObject<Item> WHITE_FOX_SCROLL = register("white_fox_scroll", ItemFoxScroll::new);
    public static final RegistryObject<Item> SERVANT_BELL = register("servant_bell", ItemServantBell::new);
    public static final RegistryObject<Item> TRUMPET = register("trumpet", ItemTrumpet::new);

    // 女仆床
    public static final RegistryObject<Item> PINK_MAID_BED = register("pink_maid_bed", id -> new ItemMaidBed(id, InitBlocks.PINK_MAID_BED));
    public static final RegistryObject<Item> WHITE_MAID_BED = register("white_maid_bed", id -> new ItemMaidBed(id, InitBlocks.WHITE_MAID_BED));
    public static final RegistryObject<Item> BLACK_MAID_BED = register("black_maid_bed", id -> new ItemMaidBed(id, InitBlocks.BLACK_MAID_BED));
    public static final RegistryObject<Item> YELLOW_MAID_BED = register("yellow_maid_bed", id -> new ItemMaidBed(id, InitBlocks.YELLOW_MAID_BED));
    public static final RegistryObject<Item> BLUE_MAID_BED = register("blue_maid_bed", id -> new ItemMaidBed(id, InitBlocks.BLUE_MAID_BED));
    public static final RegistryObject<Item> GREEN_MAID_BED = register("green_maid_bed", id -> new ItemMaidBed(id, InitBlocks.GREEN_MAID_BED));
    public static final RegistryObject<Item> PURPLE_MAID_BED = register("purple_maid_bed", id -> new ItemMaidBed(id, InitBlocks.PURPLE_MAID_BED));

    // 家具
    public static final RegistryObject<Item> CHAIR = register("chair", ItemChair::new);
    public static final RegistryObject<Item> PICNIC_BASKET = register("picnic_basket", ItemPicnicBasket::new);
    public static final RegistryObject<Item> SNACK_CABINET = register("snack_cabinet", ItemSnackCabinet::new);
    public static final RegistryObject<Item> SCARECROW = register("scarecrow", ItemScarecrow::new);
    public static final RegistryObject<Item> MAID_BEACON = register("maid_beacon", ItemMaidBeacon::new);

    // 杂项工具
    public static final RegistryObject<Item> POWER_POINT = register("power_point", ItemPowerPoint::new);
    public static final RegistryObject<Item> WIRELESS_IO = register("wireless_io", ItemWirelessIO::new);
    public static final RegistryObject<Item> KAPPA_COMPASS = register("kappa_compass", ItemKappaCompass::new);
    public static final RegistryObject<Item> EXTINGUISHER = register("extinguisher", ItemExtinguisher::new);
    public static final RegistryObject<Item> ENTITY_ID_COPY = register("entity_id_copy", ItemEntityIdCopy::new);
    public static final RegistryObject<Item> BROOM = register("broom", ItemBroom::new);

    // 模型与展示相关
    public static final RegistryObject<Item> GARAGE_KIT = register("garage_kit", ItemGarageKit::new);
    public static final RegistryObject<Item> MODEL_SWITCHER = register("model_switcher", ItemModelSwitcher::new);
    public static final RegistryObject<Item> CHAIR_SHOW = register("chair_show", ItemChairShow::new);
    public static final RegistryObject<Item> CHISEL = register("chisel", ItemChisel::new);

    // 调试与辅助工具
    public static final RegistryObject<Item> FAVORABILITY_TOOL_ADD = register("favorability_tool_add", id -> new ItemFavorabilityTool(id, "add"));
    public static final RegistryObject<Item> FAVORABILITY_TOOL_REDUCE = register("favorability_tool_reduce", id -> new ItemFavorabilityTool(id, "reduce"));
    public static final RegistryObject<Item> FAVORABILITY_TOOL_FULL = register("favorability_tool_full", id -> new ItemFavorabilityTool(id, "full"));
    public static final RegistryObject<Item> OWNER_CONVERSION_TOOL = register("owner_conversion_tool", ItemOwnerConversionTool::new);
    public static final RegistryObject<Item> SUBSTITUTE_JIZO = register("substitute_jizo", ItemSubstituteJizo::new);

    // 成就图标
    public static final RegistryObject<Item> CHANGE_CHAIR_MODEL = register("change_chair_model", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> CHANGE_MAID_MODEL = register("change_maid_model", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> MAID_100_HEALTHY = register("maid_100_healthy", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> KILL_100 = register("kill_100", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> KILL_SLIME_300 = register("kill_slime_300", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> ALL_NETHERITE_EQUIPMENT = register("all_netherite_equipment", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> KILL_WITHER = register("kill_wither", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> KILL_DRAGON = register("kill_dragon", ItemAdvancementIcon::new);
    public static final RegistryObject<Item> TACZ_GUN_ICON = register("tacz_gun_icon", ItemAdvancementIcon::new);

    // 棋类
    public static final RegistryObject<Item> GOMOKU = register("gomoku", id ->
            new BlockItem(InitBlocks.GOMOKU.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.gomoku"))
    );

    public static final RegistryObject<Item> CCHESS = register("cchess", id ->
            new BlockItem(InitBlocks.CCHESS.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.cchess"))
    );

    public static final RegistryObject<Item> WCHESS = register("wchess", id ->
            new BlockItem(InitBlocks.WCHESS.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.wchess"))
    );

    // 娱乐方块
    public static final RegistryObject<Item> KEYBOARD = register("keyboard", id ->
            new BlockItem(InitBlocks.KEYBOARD.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.keyboard"))
    );

    public static final RegistryObject<Item> BOOKSHELF = register("bookshelf", id ->
            new BlockItem(InitBlocks.BOOKSHELF.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.bookshelf"))
    );

    public static final RegistryObject<Item> COMPUTER = register("computer", id ->
            new BlockItem(InitBlocks.COMPUTER.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .overrideDescription("block.touhou_little_maid.computer"))
    );

    // 神龛
    public static final RegistryObject<Item> SHRINE = register("shrine", id ->
            new BlockItem(InitBlocks.SHRINE.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .rarity(Rarity.RARE)
                    .overrideDescription("block.touhou_little_maid.shrine"))
    );
}
