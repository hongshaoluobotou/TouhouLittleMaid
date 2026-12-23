package com.github.tartaricacid.touhoulittlemaid.inventory.container;

import com.github.tartaricacid.touhoulittlemaid.api.backpack.ITriggerSlotChange;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidBackpackChangeEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.MaidBackpackHandler;
import com.github.tartaricacid.touhoulittlemaid.item.BackpackLevel;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import javax.annotation.Nullable;

import static net.minecraft.world.inventory.InventoryMenu.*;

public abstract class MaidMainContainer extends AbstractMaidContainer {
    protected static final int PLAYER_INVENTORY_SIZE = 36;
    protected static final Identifier EMPTY_MAINHAND_SLOT = Identifier.parse("container/slot/sword");
    protected static final Identifier EMPTY_BACK_SHOW_SLOT = IdentifierUtil.modLoc("container/slot/back_show");
    protected static final Identifier[] TEXTURE_EMPTY_SLOTS = new Identifier[]{EMPTY_ARMOR_SLOT_BOOTS, EMPTY_ARMOR_SLOT_LEGGINGS, EMPTY_ARMOR_SLOT_CHESTPLATE, EMPTY_ARMOR_SLOT_HELMET};
    protected static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public MaidMainContainer(MenuType<?> type, int id, Inventory inventory, int entityId) {
        super(type, id, inventory, entityId);
        if (maid != null) {
            this.addMaidArmorInv();
            this.addMaidHandInv();
            this.addMainDefaultInv();
            this.addBackpackInv(inventory);
        }
    }

    protected void addMaidHandInv() {
        Container capability = maid.getHandsInvWrapper();
        if (capability != null) {
//#if MC<260400
            addSlot(new Slot(capability, 0, 87, 77) {
//#else
            addSlot(new Slot(capability, 0, 87, 77, Slot.Section.EQUIPMENT) {
//#endif
                @Override
                public Identifier getNoItemIcon() {
                    return EMPTY_MAINHAND_SLOT;
                }
            });
//#if MC<260400
            addSlot(new Slot(capability, 1, 121, 77) {
//#else
            addSlot(new Slot(capability, 1, 121, 77, Slot.Section.EQUIPMENT) {
//#endif
                @Override
                public Identifier getNoItemIcon() {
                    return EMPTY_ARMOR_SLOT_SHIELD;
                }
            });
        }

    }

    protected void addMaidArmorInv() {
        Container capability = maid.getArmorInvWrapper();
        if (capability != null) {
            for (int i = 0; i < 2; ++i) {
                for (int j = 0; j < 2; j++) {
                    final EquipmentSlot equipmentSlot = SLOT_IDS[2 * i + j];
//#if MC<260400
                    addSlot(new Slot(capability, 3 - 2 * i - j, 94 + 20 * j, 37 + 20 * i) {
//#else
                    addSlot(new Slot(capability, 3 - 2 * i - j, 94 + 20 * j, 37 + 20 * i, Slot.Section.EQUIPMENT) {
//#endif
                        @Override
                        public int getMaxStackSize() {
                            return 1;
                        }

                        @Override
                        public boolean mayPlace(ItemStack stack) {
                            // 26.3 装备校验：原 bbd255f3 使用 stack.canEquip(equipmentSlot, maid)，
                            // 该 API 已在 26.3 移除，改为 EQUIPPABLE 组件校验（equippable.slot() == 目标槽位）。
                            // 非装备物品（无 EQUIPPABLE 组件且非主手）一律拒绝，防止任意物塞进装备槽。
                            return maid.isEquippableInSlot(stack, equipmentSlot) && stack.getItem().canFitInsideContainerItems();
                        }

                        @Override
                        public boolean mayPickup(Player playerIn) {
                            ItemStack itemstack = this.getItem();
                            boolean curseEnchant = !itemstack.isEmpty() && !playerIn.isCreative()
                                    && EnchantmentHelper.has(itemstack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
                            return !curseEnchant && super.mayPickup(playerIn);
                        }

                        @Override
                        public Identifier getNoItemIcon() {
                            return TEXTURE_EMPTY_SLOTS[equipmentSlot.getIndex()];
                        }
                    });
                }
            }
        }

    }

    protected void addMainDefaultInv() {
        // 默认背包
        for (int i = 0; i < BackpackLevel.EMPTY_CAPACITY; i++) {
            addSlot(BackpackSlot.create(maid, i, 143 + 18 * i, 37));
        }
    }

    protected abstract void addBackpackInv(Inventory inventory);

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack1 = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack2 = slot.getItem();
            stack1 = stack2.copy();

            if (index < PLAYER_INVENTORY_SIZE) {
                if (!this.moveItemStackTo(stack2, PLAYER_INVENTORY_SIZE, this.slots.size(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack2, 0, PLAYER_INVENTORY_SIZE, true)) {
                return ItemStack.EMPTY;
            }

            if (stack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack2.getCount() == stack1.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack2);
            // 触发 Shift 点击取出事件
            if (slot instanceof ITriggerSlotChange slotChange) {
                slotChange.onShiftTakeoff(player, stack1);
            }
        }
        return stack1;
    }

    public static class BackpackSlot extends Slot implements ITriggerSlotChange {
        private final EntityMaid maid;

        private BackpackSlot(EntityMaid maid, int index, int xPosition, int yPosition) {
//#if MC<260400
            super(maid.getMaidInv(), index, xPosition, yPosition);
//#else
            super(maid.getMaidInv(), index, xPosition, yPosition, Slot.Section.CONTAINER);
//#endif
            this.maid = maid;
        }

        public static BackpackSlot create(EntityMaid maid, int index, int xPosition, int yPosition) {
            return new BackpackSlot(maid, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            // Shift 合并已有物品时，原版只检查槽位容量。
            return this.mayPlace(stack) ? super.getMaxStackSize(stack) : 0;
        }

        @Override
        @Nullable
        public Identifier getNoItemIcon() {
            return getContainerSlot() == MaidBackpackHandler.BACKPACK_ITEM_SLOT ? EMPTY_BACK_SHOW_SLOT : super.getNoItemIcon();
        }

        @Override
        public void onShiftTakeoff(@Nullable Player player, ItemStack stack) {
            if (!maid.level.isClientSide() && !stack.isEmpty()) {
                Platform.get().postEvent(new MaidBackpackChangeEvent.TakeOff(maid, stack));
            }
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            this.onShiftTakeoff(player, stack);
        }

        @Override
        public void setByPlayer(ItemStack stack) {
            super.setByPlayer(stack);
            if (!maid.level.isClientSide() && !stack.isEmpty()) {
                Platform.get().postEvent(new MaidBackpackChangeEvent.PutOn(maid, stack));
            }
        }
    }
}
