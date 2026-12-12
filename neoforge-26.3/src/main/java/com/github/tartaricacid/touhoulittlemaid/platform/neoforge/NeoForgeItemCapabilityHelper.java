package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.item.ItemTransferContainer;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Objects;

/**
 * NeoForge 端的物品容器访问实现，把 Capability / Transfer API 适配为 vanilla {@link Container} 视图。
 */
public final class NeoForgeItemCapabilityHelper implements IItemCapabilityHelper {
    @Override
    public boolean canShear(ItemStack stack) {
        return stack.canPerformAction(ItemAbilities.SHEARS_HARVEST);
    }

    @Override
    public boolean canCastFishingRod(ItemStack stack) {
        return stack.canPerformAction(ItemAbilities.FISHING_ROD_CAST);
    }

    @Override
    public Container getEntityContainer(Entity entity, Direction side) {
        return wrap(entity.getCapability(Capabilities.Item.ENTITY, null));
    }

    @Override
    public Container getBlockContainer(BlockEntity blockEntity, Direction side) {
        if (blockEntity == null || blockEntity.getLevel() == null) {
            return null;
        }
        return wrap(blockEntity.getLevel().getCapability(Capabilities.Item.BLOCK, blockEntity.getBlockPos(), side));
    }

    @Override
    public Container getItemContainer(ItemStack stack) {
        return null;
    }

    private static Container wrap(ResourceHandler<ItemResource> handler) {
        return handler == null ? null : new HandlerContainer(handler);
    }

    /**
     * 把 {@link ResourceHandler} 适配为只读 + 写入的 vanilla 容器视图
     */
    private record HandlerContainer(ResourceHandler<ItemResource> handler) implements ItemTransferContainer {
        @Override
        public int getContainerSize() {
            return this.handler.size();
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < this.handler.size(); i++) {
                if (this.handler.getAmountAsLong(i) > 0) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot < 0 || slot >= this.handler.size()) {
                return ItemStack.EMPTY;
            }
            int amount = (int) Math.min(Integer.MAX_VALUE, Math.max(0, this.handler.getAmountAsLong(slot)));
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            return this.handler.getResource(slot).toStack(amount);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return this.extractItem(slot, amount, false);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= this.handler.size()) {
                return ItemStack.EMPTY;
            }
            return this.removeItem(slot, Integer.MAX_VALUE);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot < 0 || slot >= this.handler.size()) {
                return;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                long existingAmount = this.handler.getAmountAsLong(slot);
                ItemResource existingResource = this.handler.getResource(slot);
                // ResourceHandler's extraction API takes an int. Never truncate a larger
                // existing amount: replacing it would otherwise leave an untracked remainder.
                if (existingAmount > Integer.MAX_VALUE) {
                    return;
                }
                if (existingAmount > 0 && this.handler.extract(slot, existingResource, (int) existingAmount, transaction) != existingAmount) {
                    return;
                }
                if (!stack.isEmpty()) {
                    long inserted = this.handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
                    if (inserted != stack.getCount()) {
                        return;
                    }
                }
                transaction.commit();
            }
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot < 0 || slot >= this.handler.size() || stack.isEmpty()) {
                return stack;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = this.handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
                if (!simulate) {
                    transaction.commit();
                }
                return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
            }
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot >= this.handler.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemResource resource = this.handler.getResource(slot);
            if (resource.isEmpty()) {
                return ItemStack.EMPTY;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = this.handler.extract(slot, resource, amount, transaction);
                if (!simulate) {
                    transaction.commit();
                }
                return extracted <= 0 ? ItemStack.EMPTY : resource.toStack(extracted);
            }
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < this.handler.size(); i++) {
                this.removeItemNoUpdate(i);
            }
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof HandlerContainer other && Objects.equals(other.handler, this.handler);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(this.handler);
        }
    }
}
