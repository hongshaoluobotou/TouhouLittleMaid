package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.MapMaker;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * 女仆装备栏的容器视图。
 *
 * <p>原版 {@code LivingEntityEquipmentWrapper} 限定了实体的主副手槽的装备，
 * 这里改为不限制物品类型。
 */
public final class EntityMaidEquipmentWrapper {
    private static final Map<EntityMaid, EntityMaidEquipmentWrapper> WRAPPERS =
            new MapMaker().weakKeys().weakValues().makeMap();

    private final EntityMaid maid;
    private final Map<EquipmentSlot.Type, EquipmentSlotContainer> byType =
            new java.util.EnumMap<>(EquipmentSlot.Type.class);

    private EntityMaidEquipmentWrapper(EntityMaid maid) {
        this.maid = maid;
        for (EquipmentSlot.Type type : EquipmentSlot.Type.values()) {
            this.byType.put(type, new EquipmentSlotContainer(maid, type));
        }
    }

    /**
     * 取得指定装备类型（护甲 / 主副手）的容器视图
     */
    public static Container of(EntityMaid entity, EquipmentSlot.Type equipmentType) {
        return WRAPPERS.computeIfAbsent(entity, EntityMaidEquipmentWrapper::new).byType.get(equipmentType);
    }

    /**
     * 装备类型对应的容器视图，按 {@link EquipmentSlot#getIndex()} 映射到槽位
     */
    private record EquipmentSlotContainer(EntityMaid maid, EquipmentSlot.Type type) implements Container {
        @Override
        public int getContainerSize() {
            int count = 0;
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.getType() == this.type) {
                    count++;
                }
            }
            return count;
        }

        @Override
        public boolean isEmpty() {
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.getType() == this.type && !this.maid.getItemBySlot(slot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slotIndex) {
            EquipmentSlot slot = resolve(slotIndex);
            return slot == null ? ItemStack.EMPTY : this.maid.getItemBySlot(slot);
        }

        @Override
        public ItemStack removeItem(int slotIndex, int amount) {
            EquipmentSlot slot = resolve(slotIndex);
            if (slot == null) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = this.maid.getItemBySlot(slot);
            if (stack.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack result = stack.split(Math.min(amount, stack.getCount()));
            if (stack.isEmpty()) {
                this.maid.setItemSlot(slot, ItemStack.EMPTY);
            }
            return result;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slotIndex) {
            EquipmentSlot slot = resolve(slotIndex);
            if (slot == null) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = this.maid.getItemBySlot(slot);
            this.maid.setItemSlot(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slotIndex, ItemStack stack) {
            EquipmentSlot slot = resolve(slotIndex);
            if (slot != null) {
                this.maid.setItemSlot(slot, stack);
            }
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.getType() == this.type) {
                    this.maid.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }

        private EquipmentSlot resolve(int slotIndex) {
            int index = 0;
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.getType() == this.type) {
                    if (index == slotIndex) {
                        return slot;
                    }
                    index++;
                }
            }
            return null;
        }
    }
}
