package com.github.tartaricacid.touhoulittlemaid.inventory;

import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntSupplier;

/**
 * 基于 vanilla {@link Container} 的定长物品栏。
 *
 * <p>用于替代 NeoForge 的 {@code ItemStacksResourceHandler}，两端共用。
 * 槽位数为可变值，通过 {@link IntSupplier} 提供。
 */
public class ItemStackContainer implements Container {
    private final ItemStack[] stacks;
    private final IntSupplier sizeProvider;
    private final Runnable onChanged;

    public ItemStackContainer(int size) {
        this(size, () -> size, () -> {
        });
    }

    public ItemStackContainer(int size, IntSupplier sizeProvider, Runnable onChanged) {
        this.stacks = new ItemStack[Math.max(size, 1)];
        for (int i = 0; i < this.stacks.length; i++) {
            this.stacks[i] = ItemStack.EMPTY;
        }
        this.sizeProvider = sizeProvider;
        this.onChanged = onChanged;
    }

    @Override
    public int getContainerSize() {
        return Math.min(this.sizeProvider.getAsInt(), this.stacks.length);
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.stacks[i].isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.getContainerSize() ? this.stacks[slot] : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = this.getItem(slot);
        if (stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        int removed = Math.min(amount, stack.getCount());
        ItemStack result = stack.split(removed);
        if (stack.isEmpty()) {
            this.stacks[slot] = ItemStack.EMPTY;
        }
        this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = this.getItem(slot);
        this.stacks[slot] = ItemStack.EMPTY;
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.stacks.length) {
            return;
        }
        this.stacks[slot] = stack;
        this.setChanged();
    }

    @Override
    public void setChanged() {
        this.onChanged.run();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.stacks.length; i++) {
            this.stacks[i] = ItemStack.EMPTY;
        }
        this.setChanged();
    }

    /**
     * @return 槽位数量提供器
     */
    public IntSupplier sizeProvider() {
        return this.sizeProvider;
    }

    /**
     * 把所有槽位读出为列表（可变长度）
     */
    public java.util.List<ItemStack> toList() {
        return ItemsUtil.containerToItemList(this);
    }
}
