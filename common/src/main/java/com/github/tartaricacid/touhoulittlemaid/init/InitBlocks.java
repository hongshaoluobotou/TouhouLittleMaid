package com.github.tartaricacid.touhoulittlemaid.init;

import java.util.Set;
import com.github.tartaricacid.touhoulittlemaid.block.*;
import com.github.tartaricacid.touhoulittlemaid.blockentity.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;


public final class InitBlocks {
    private static RegistryObject<Block> registerBlock(String name, java.util.function.Function<Identifier, ? extends Block> factory) {
        return InitHelper.register(BuiltInRegistries.BLOCK, name, id -> factory.apply(id));
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntityType<?>> RegistryObject<T> registerBlockEntity(
            String name, java.util.function.Supplier<T> factory) {
        return (RegistryObject<T>) InitHelper.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, name, factory::get);
    }


    public static RegistryObject<Block> PINK_MAID_BED = registerBlock("pink_maid_bed", id -> new BlockMaidBed(id, DyeColor.PINK));
    public static RegistryObject<Block> WHITE_MAID_BED = registerBlock("white_maid_bed", id -> new BlockMaidBed(id, DyeColor.WHITE));
    public static RegistryObject<Block> BLACK_MAID_BED = registerBlock("black_maid_bed", id -> new BlockMaidBed(id, DyeColor.BLACK));
    public static RegistryObject<Block> YELLOW_MAID_BED = registerBlock("yellow_maid_bed", id -> new BlockMaidBed(id, DyeColor.YELLOW));
    public static RegistryObject<Block> BLUE_MAID_BED = registerBlock("blue_maid_bed", id -> new BlockMaidBed(id, DyeColor.BLUE));
    public static RegistryObject<Block> GREEN_MAID_BED = registerBlock("green_maid_bed", id -> new BlockMaidBed(id, DyeColor.GREEN));
    public static RegistryObject<Block> PURPLE_MAID_BED = registerBlock("purple_maid_bed", id -> new BlockMaidBed(id, DyeColor.PURPLE));

    public static RegistryObject<Block> ALTAR = registerBlock("altar", BlockAltar::new);
    public static RegistryObject<Block> STATUE = registerBlock("statue", BlockStatue::new);
    public static RegistryObject<Block> GARAGE_KIT = registerBlock("garage_kit", BlockGarageKit::new);
    public static RegistryObject<Block> MAID_BEACON = registerBlock("maid_beacon", BlockMaidBeacon::new);
    public static RegistryObject<Block> MODEL_SWITCHER = registerBlock("model_switcher", BlockModelSwitcher::new);
    public static RegistryObject<Block> PICNIC_MAT = registerBlock("picnic_mat", BlockPicnicMat::new);
    public static RegistryObject<Block> GOMOKU = registerBlock("gomoku", BlockGomoku::new);
    public static RegistryObject<Block> CCHESS = registerBlock("cchess", BlockCChess::new);
    public static RegistryObject<Block> WCHESS = registerBlock("wchess", BlockWChess::new);
    public static RegistryObject<Block> KEYBOARD = registerBlock("keyboard", BlockKeyboard::new);
    public static RegistryObject<Block> BOOKSHELF = registerBlock("bookshelf", BlockBookshelf::new);
    public static RegistryObject<Block> COMPUTER = registerBlock("computer", BlockComputer::new);
    public static RegistryObject<Block> SHRINE = registerBlock("shrine", BlockShrine::new);
    public static RegistryObject<Block> SCARECROW = registerBlock("scarecrow", BlockScarecrow::new);
    public static RegistryObject<Block> SNACK_CABINET = registerBlock("snack_cabinet", BlockSnackCabinet::new);

    public static RegistryObject<BlockEntityType<BlockEntityAltar>> ALTAR_BE = registerBlockEntity("altar",
            () -> new BlockEntityType<>(BlockEntityAltar::new, java.util.Set.of(ALTAR.get())));

    public static RegistryObject<BlockEntityType<BlockEntityStatue>> STATUE_BE = registerBlockEntity("statue",
            () -> new BlockEntityType<>(BlockEntityStatue::new, java.util.Set.of(STATUE.get())));

    public static RegistryObject<BlockEntityType<BlockEntityGarageKit>> GARAGE_KIT_BE = registerBlockEntity("garage_kit", () ->
            new BlockEntityType<>(BlockEntityGarageKit::new, java.util.Set.of(GARAGE_KIT.get())));

    public static RegistryObject<BlockEntityType<BlockEntityMaidBeacon>> MAID_BEACON_BE = registerBlockEntity("maid_beacon",
            () -> new BlockEntityType<>(BlockEntityMaidBeacon::new, java.util.Set.of(MAID_BEACON.get())));

    public static RegistryObject<BlockEntityType<BlockEntityModelSwitcher>> MODEL_SWITCHER_BE = registerBlockEntity("model_switcher",
            () -> new BlockEntityType<>(BlockEntityModelSwitcher::new, java.util.Set.of(MODEL_SWITCHER.get())));

    public static RegistryObject<BlockEntityType<BlockEntityGomoku>> GOMOKU_BE = registerBlockEntity("gomoku",
            () -> new BlockEntityType<>(BlockEntityGomoku::new, java.util.Set.of(GOMOKU.get())));

    public static RegistryObject<BlockEntityType<BlockEntityCChess>> CCHESS_BE = registerBlockEntity("cchess",
            () -> new BlockEntityType<>(BlockEntityCChess::new, java.util.Set.of(CCHESS.get())));

    public static RegistryObject<BlockEntityType<BlockEntityWChess>> WCHESS_BE = registerBlockEntity("wchess",
            () -> new BlockEntityType<>(BlockEntityWChess::new, java.util.Set.of(WCHESS.get())));

    public static RegistryObject<BlockEntityType<BlockEntityKeyboard>> KEYBOARD_BE = registerBlockEntity("keyboard",
            () -> new BlockEntityType<>(BlockEntityKeyboard::new, java.util.Set.of(KEYBOARD.get())));

    public static RegistryObject<BlockEntityType<BlockEntityBookshelf>> BOOKSHELF_BE = registerBlockEntity("bookshelf",
            () -> new BlockEntityType<>(BlockEntityBookshelf::new, java.util.Set.of(BOOKSHELF.get())));

    public static RegistryObject<BlockEntityType<BlockEntityComputer>> COMPUTER_BE = registerBlockEntity("computer",
            () -> new BlockEntityType<>(BlockEntityComputer::new, java.util.Set.of(COMPUTER.get())));

    public static RegistryObject<BlockEntityType<BlockEntityShrine>> SHRINE_BE = registerBlockEntity("shrine",
            () -> new BlockEntityType<>(BlockEntityShrine::new, java.util.Set.of(SHRINE.get())));

    public static RegistryObject<BlockEntityType<BlockEntityPicnicMat>> PICNIC_MAT_BE = registerBlockEntity("picnic_mat",
            () -> new BlockEntityType<>(BlockEntityPicnicMat::new, java.util.Set.of(PICNIC_MAT.get())));

    public static RegistryObject<BlockEntityType<BlockEntitySnackCabinet>> SNACK_CABINET_BE = registerBlockEntity("snack_cabinet",
            () -> new BlockEntityType<>(BlockEntitySnackCabinet::new, java.util.Set.of(SNACK_CABINET.get())));

    public static RegistryObject<BlockEntityType<BlockEntityMaidBed>> MAID_BED_BE = registerBlockEntity("maid_bed",
            () -> new BlockEntityType<BlockEntityMaidBed>(BlockEntityMaidBed::new,
                    java.util.Set.of(
                            PINK_MAID_BED.get(), WHITE_MAID_BED.get(), BLACK_MAID_BED.get(),
                            YELLOW_MAID_BED.get(), BLUE_MAID_BED.get(), GREEN_MAID_BED.get(),
                            PURPLE_MAID_BED.get()
                    ))
    );
}
