package com.github.tartaricacid.touhoulittlemaid.entity.task.crop;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.task.ISpecialCropHandler;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;

public class SpecialCropManager {
    /**
     * 加载器侧追加的作物处理器注册器
     */
    private static final java.util.List<java.util.function.Consumer<SpecialCropManager>> EXTRA_HANDLER_REGISTRARS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * 注册一个额外的作物处理器注册器
     */
    public static void addExtraHandlerRegistrar(java.util.function.Consumer<SpecialCropManager> registrar) {
        EXTRA_HANDLER_REGISTRARS.add(registrar);
    }

    private static Map<Item, ISpecialCropHandler> ITEM_SEED_HANDLERS = Maps.newHashMap();
    private static Map<Block, ISpecialCropHandler> BLOCK_CROP_HANDLERS = Maps.newHashMap();

    private SpecialCropManager() {
    }

    public static void init() {
        SpecialCropManager manager = new SpecialCropManager();

        manager.add(Items.NETHER_WART, Blocks.NETHER_WART, new NetherWartCropHandler());
        // 软依赖模组的作物由加载器通过 addExtraHandlerRegistrar 追加
        EXTRA_HANDLER_REGISTRARS.forEach(registrar -> registrar.accept(manager));
        for (ILittleMaid littleMaid : TouhouLittleMaid.EXTENSIONS) {
            littleMaid.registerSpecialCropHandler(manager);
        }

        ITEM_SEED_HANDLERS = ImmutableMap.copyOf(ITEM_SEED_HANDLERS);
        BLOCK_CROP_HANDLERS = ImmutableMap.copyOf(BLOCK_CROP_HANDLERS);
    }

    public static Map<Item, ISpecialCropHandler> getItemSeedHandlers() {
        return ITEM_SEED_HANDLERS;
    }

    public static Map<Block, ISpecialCropHandler> getBlockCropHandlers() {
        return BLOCK_CROP_HANDLERS;
    }

    public void add(Item seed, Block crop, ISpecialCropHandler handler) {
        ITEM_SEED_HANDLERS.put(seed, handler);
        BLOCK_CROP_HANDLERS.put(crop, handler);
    }

    public void addSeed(Item seed, ISpecialCropHandler handler) {
        ITEM_SEED_HANDLERS.put(seed, handler);
    }

    public void addCrop(Block crop, ISpecialCropHandler handler) {
        BLOCK_CROP_HANDLERS.put(crop, handler);
    }
}
