package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.EntityMaidEquipmentWrapper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 女仆全部物品栏的组合容器视图。
 *
 * <p>依次包含护甲、主副手、背包、饰品、隐藏栏与任务栏，用于统一遍历与查找。
 */
public class MaidAllInvContainer implements Container {
    private final EntityMaid maid;

    public MaidAllInvContainer(EntityMaid maid) {
        this.maid = maid;
    }

    private Container[] parts() {
        return new Container[]{
                (Container) EntityMaidEquipmentWrapper.of(this.maid, EquipmentSlot.Type.HUMANOID_ARMOR),
                (Container) EntityMaidEquipmentWrapper.of(this.maid, EquipmentSlot.Type.HAND),
                this.maid.getItemManager().getMaidInv(),
                this.maid.getMaidBauble(),
                this.maid.getItemManager().getHideInv(),
                this.maid.getItemManager().getTaskInv()
        };
    }

    @Override
    public int getContainerSize() {
        int size = 0;
        for (Container part : this.parts()) {
            size += part.getContainerSize();
        }
        return size;
    }

    @Override
    public boolean isEmpty() {
        for (Container part : this.parts()) {
            if (!part.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        int offset = slot;
        for (Container part : this.parts()) {
            int size = part.getContainerSize();
            if (offset < size) {
                return part.getItem(offset);
            }
            offset -= size;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        int offset = slot;
        for (Container part : this.parts()) {
            int size = part.getContainerSize();
            if (offset < size) {
                return part.removeItem(offset, amount);
            }
            offset -= size;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        int offset = slot;
        for (Container part : this.parts()) {
            int size = part.getContainerSize();
            if (offset < size) {
                return part.removeItemNoUpdate(offset);
            }
            offset -= size;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        int offset = slot;
        for (Container part : this.parts()) {
            int size = part.getContainerSize();
            if (offset < size) {
                part.setItem(offset, stack);
                return;
            }
            offset -= size;
        }
    }

    @Override
    public void setChanged() {
        for (Container part : this.parts()) {
            part.setChanged();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (Container part : this.parts()) {
            part.clearContent();
        }
    }

    /**
     * @return 便捷地取得主手物品
     */
    public ItemStack getMainHand() {
        return this.maid.getItemInHand(InteractionHand.MAIN_HAND);
    }
}
