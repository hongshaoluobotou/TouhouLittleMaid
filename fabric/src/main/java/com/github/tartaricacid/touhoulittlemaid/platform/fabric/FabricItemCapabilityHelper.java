package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.item.ItemTransferContainer;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabric item storage access adapted to the shared container and transfer interfaces.
 */
public final class FabricItemCapabilityHelper implements IItemCapabilityHelper {
    @Override
    public Container getEntityContainer(Entity entity, Direction side) {
        return entity instanceof Container container ? container : null;
    }

    @Override
    public Container getBlockContainer(BlockEntity blockEntity, Direction side) {
        if (blockEntity == null || blockEntity.getLevel() == null) {
            return null;
        }
        var level = blockEntity.getLevel();
        var pos = blockEntity.getBlockPos();
        Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, side);
        if (storage != null) {
            return new FabricStorageContainer(storage);
        }
        // The lookup's vanilla fallback already wraps Container/WorldlyContainer and double chests.
        // Returning the raw Container here would bypass side restrictions and double-chest merging.
        return null;
    }

    @Override
    public Container getItemContainer(ItemStack stack) {
        return null;
    }

    private static final class FabricStorageContainer implements ItemTransferContainer {
        private final Storage<ItemVariant> storage;
        private final SlottedStorage<ItemVariant> slotted;
        private final List<StorageView<ItemVariant>> views;

        @SuppressWarnings("unchecked")
        private FabricStorageContainer(Storage<ItemVariant> storage) {
            this.storage = storage;
            this.slotted = storage instanceof SlottedStorage<?> value ? (SlottedStorage<ItemVariant>) value : null;
            // Non-slotted views can change as contents change. Bind a stable snapshot to this
            // container so reads/extracts keep referring to the same view for its lifetime.
            this.views = this.slotted == null ? snapshot(storage) : List.of();
        }

        private static List<StorageView<ItemVariant>> snapshot(Storage<ItemVariant> storage) {
            List<StorageView<ItemVariant>> result = new ArrayList<>();
            storage.iterator().forEachRemaining(result::add);
            return List.copyOf(result);
        }

        private int slots() {
            return this.slotted != null ? this.slotted.getSlotCount() : this.views.size() + 1;
        }

        @SuppressWarnings("unchecked")
        private SingleSlotStorage<ItemVariant> slot(int index) {
            return this.slotted.getSlot(index);
        }

        private long amount(int index) {
            if (index < 0 || index >= this.slots()) {
                return 0;
            }
            long amount = this.slotted != null ? this.slot(index).getAmount()
                    : index < this.views.size() ? this.views.get(index).getAmount() : 0;
            return Math.min(Integer.MAX_VALUE, Math.max(0, amount));
        }

        private ItemVariant resource(int index) {
            if (index < 0 || index >= this.slots()) {
                return ItemVariant.blank();
            }
            return this.slotted != null ? this.slot(index).getResource()
                    : index < this.views.size() ? this.views.get(index).getResource() : ItemVariant.blank();
        }

        @Override
        public int getContainerSize() {
            return this.slots();
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < this.slots(); i++) {
                if (this.amount(i) > 0) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            long amount = this.amount(slot);
            return amount <= 0 ? ItemStack.EMPTY : this.resource(slot).toStack((int) amount);
        }

        @Override
        public ItemStack insertItem(int index, ItemStack stack, boolean simulate) {
            if (index < 0 || index >= this.slots() || stack.isEmpty()) {
                return stack;
            }
            ItemVariant variant = ItemVariant.of(stack);
            if (this.slotted == null && index != this.views.size()) {
                return stack.copy();
            }
            try (Transaction transaction = Transaction.openOuter()) {
                long inserted;
                if (this.slotted != null) {
                    inserted = this.slot(index).insert(variant, stack.getCount(), transaction);
                } else if (index == this.views.size()) {
                    inserted = this.storage.insert(variant, stack.getCount(), transaction);
                } else {
                    return stack.copy();
                }
                if (!simulate) {
                    transaction.commit();
                }
                return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - (int) inserted);
            }
        }

        @Override
        public ItemStack extractItem(int index, int amount, boolean simulate) {
            if (index < 0 || index >= this.slots() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemVariant variant = this.resource(index);
            if (variant.isBlank()) {
                return ItemStack.EMPTY;
            }
            try (Transaction transaction = Transaction.openOuter()) {
                long extracted;
                if (this.slotted != null) {
                    extracted = this.slot(index).extract(variant, amount, transaction);
                } else if (index < this.views.size()) {
                    extracted = this.views.get(index).extract(variant, amount, transaction);
                } else {
                    return ItemStack.EMPTY;
                }
                if (!simulate) {
                    transaction.commit();
                }
                return extracted <= 0 ? ItemStack.EMPTY : variant.toStack((int) extracted);
            }
        }

        @Override
        public ItemStack removeItem(int index, int amount) {
            return this.extractItem(index, amount, false);
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            return this.extractItem(index, (int) Math.min(Integer.MAX_VALUE, this.amount(index)), false);
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            if (index < 0 || index >= this.slots()) {
                return;
            }
            if (this.slotted == null && index != this.views.size()) {
                return;
            }
            try (Transaction transaction = Transaction.openOuter()) {
                ItemVariant old = this.resource(index);
                long oldAmount = this.slotted != null
                        ? this.slot(index).getAmount()
                        : this.views.get(index).getAmount();
                if (oldAmount > 0 && this.extract(index, old, oldAmount, transaction) != oldAmount) {
                    return;
                }
                long inserted = 0;
                if (!stack.isEmpty()) {
                    ItemVariant replacement = ItemVariant.of(stack);
                    inserted = this.slotted != null
                            ? this.slot(index).insert(replacement, stack.getCount(), transaction)
                            : this.storage.insert(replacement, stack.getCount(), transaction);
                }
                if (!stack.isEmpty() && inserted != stack.getCount()) {
                    return;
                }
                transaction.commit();
            }
        }

        private long extract(int index, ItemVariant variant, long amount, Transaction transaction) {
            return this.slotted != null ? this.slot(index).extract(variant, amount, transaction)
                    : this.views.get(index).extract(variant, amount, transaction);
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
            for (int i = 0; i < this.slots(); i++) {
                this.removeItemNoUpdate(i);
            }
        }
    }
}
