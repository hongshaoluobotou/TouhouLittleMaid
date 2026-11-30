package com.github.tartaricacid.touhoulittlemaid.blockentity;

import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.ShrineItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.world.Container;

public class BlockEntityShrine extends BlockEntityBase {
    private static final String STORAGE_ITEM = "StorageItem";
    private final com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer handler = new ShrineItemHandler();

    public BlockEntityShrine(BlockPos pos, BlockState blockState) {
        super(InitBlocks.SHRINE_BE.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ItemsUtil.saveContainer(handler, "Items", output.child(STORAGE_ITEM));
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ItemsUtil.loadContainer(handler, "Items", input.childOrEmpty(STORAGE_ITEM));
    }

    public ItemStack getStorageItem() {
        return handler.getItem(0);
    }

    public void insertStorageItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remainder = ItemsUtil.insertItemStacked(handler, stack.copy(), false, null);
        if (remainder.getCount() < stack.getCount()) {
            this.refresh();
        }
    }

    public ItemStack extractStorageItem() {
        ItemStack extract = ItemsUtil.extractItem(handler, 0, 1, false, null);
        if (!extract.isEmpty()) {
            this.refresh();
        }
        return extract;
    }

    public boolean isEmpty() {
        return handler.getItem(0).isEmpty();
    }

    public boolean canInsert(ItemStack stack) {
        return handler.canPlaceItem(0, stack);
    }
}
