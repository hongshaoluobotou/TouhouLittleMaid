package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.EntityMaidEquipmentWrapper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 女仆可用物品栏视图：背包（可变大小，位于前）+ 主手栏（位于后）。
 */
public class AvailableMaidInvContainer implements Container {
    private final EntityMaid maid;
    private final boolean handsFirst;

    public AvailableMaidInvContainer(EntityMaid maid, boolean handsFirst) {
        this.maid = maid;
        this.handsFirst = handsFirst;
    }

    private Container backpack() {
        return this.maid.getItemManager().getMaidInv();
    }

    private Container hands() {
        return EntityMaidEquipmentWrapper.of(this.maid, EquipmentSlot.Type.HAND);
    }

    private Container first() {
        return this.handsFirst ? hands() : backpack();
    }

    private Container second() {
        return this.handsFirst ? backpack() : hands();
    }

    @Override
    public int getContainerSize() {
        return this.first().getContainerSize() + this.second().getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.first().isEmpty() && this.second().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        int firstSize = this.first().getContainerSize();
        return slot < firstSize ? this.first().getItem(slot) : this.second().getItem(slot - firstSize);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        int firstSize = this.first().getContainerSize();
        return slot < firstSize ? this.first().removeItem(slot, amount)
                : this.second().removeItem(slot - firstSize, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        int firstSize = this.first().getContainerSize();
        return slot < firstSize ? this.first().removeItemNoUpdate(slot)
                : this.second().removeItemNoUpdate(slot - firstSize);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        int firstSize = this.first().getContainerSize();
        if (slot < firstSize) {
            this.first().setItem(slot, stack);
        } else {
            this.second().setItem(slot - firstSize, stack);
        }
    }

    @Override
    public void setChanged() {
        this.first().setChanged();
        this.second().setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.first().clearContent();
        this.second().clearContent();
    }

    /**
     * @return 关联的女仆
     */
    public EntityMaid getMaid() {
        return this.maid;
    }
}
