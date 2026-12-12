package com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack;

import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.api.backpack.ITriggerSlotChange;
import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidBaubleChangeEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.MaidMainContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.BaubleItemHandler;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncBaublePackage;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import com.github.tartaricacid.touhoulittlemaid.platform.menu.EntityIdMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import net.minecraft.world.Container;

public class BaubleContainer extends MaidMainContainer {
    public static final MenuType<BaubleContainer> TYPE = Platform.get().createMenuType("maid_bauble_container", (windowId, inv, data)
            -> new BaubleContainer(windowId, inv, data.readInt()));

    public BaubleContainer(int id, Inventory inventory, int entityId) {
        super(TYPE, id, inventory, entityId);
    }

    public static MenuProvider create(EntityMaid maid) {
        return new EntityIdMenuProvider(Component.literal("Maid Bauble Container"), maid.getId(), BaubleContainer::new);
    }

    @Override
    protected void addMainDefaultInv() {
        // 留空，表示不添加女仆物品栏
    }

    @Override
    protected void addBackpackInv(Inventory inventory) {
        // 0 级和 1 级：只有前两层
        // 2 级，前四层
        // 3 级及以上，全部开放
        int level = this.maid.getFavorabilityManager().getLevel();
        // 以防万一，检测是否越界
        int maxSize = maid.getMaidBauble().getContainerSize();

        for (int y = 0; y < 6; y++) {
            if (level <= 1 && y >= 2) {
                break;
            }
            if (level == 2 && y >= 4) {
                break;
            }
            for (int x = 0; x < 5; x++) {
                int index = x + y * 5;
                if (index >= maxSize) {
                    return;
                }
                addSlot(BaubleSlot.create(maid, index, 152 + 18 * x, 45 + 18 * y));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack1 = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack2 = slot.getItem();
            stack1 = stack2.copy();

            if (index < PLAYER_INVENTORY_SIZE) {
                // 先尝试移动到饰品栏
                int baubleSlots = PLAYER_INVENTORY_SIZE + 6;
                if (!this.moveItemStackTo(stack2, baubleSlots, this.slots.size(), false)) {
                    // 如果失败，再尝试移动到女仆物品栏
                    if (!this.moveItemStackTo(stack2, PLAYER_INVENTORY_SIZE, baubleSlots, false)) {
                        return ItemStack.EMPTY;
                    }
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

            // 用来修正护甲值不变化的问题
            if (PLAYER_INVENTORY_SIZE <= index && index < PLAYER_INVENTORY_SIZE + 4) {
                EquipmentSlot equipmentSlot = SLOT_IDS[index - PLAYER_INVENTORY_SIZE];
                maid.setItemSlot(equipmentSlot, stack1);
            }
            // 还有主副手
            if (PLAYER_INVENTORY_SIZE + 4 <= index && index < PLAYER_INVENTORY_SIZE + 6) {
                int slotIndex = index - PLAYER_INVENTORY_SIZE - 4;
                EquipmentSlot equipmentSlot = slotIndex == 0 ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                maid.setItemSlot(equipmentSlot, stack1);
            }
        }
        return stack1;
    }

    public static class BaubleSlot extends Slot implements ITriggerSlotChange {
        private final EntityMaid maid;

        private BaubleSlot(EntityMaid maid, int index, int xPosition, int yPosition) {
//#if MC<260400
            super(maid.getMaidBauble(), index, xPosition, yPosition);
//#else
            super(maid.getMaidBauble(), index, xPosition, yPosition, Slot.Section.EQUIPMENT);
//#endif
            this.maid = maid;
        }

        public static BaubleSlot create(EntityMaid maid, int index, int xPosition, int yPosition) {
            return new BaubleSlot(maid, index, xPosition, yPosition);
        }

        @Override
        public void onShiftTakeoff(@Nullable Player player, ItemStack stack) {
            if (maid.level.isClientSide() || stack.isEmpty()) {
                return;
            }
            IMaidBauble bauble = BaubleManager.getBauble(stack);
            if (bauble == null) {
                return;
            }
            bauble.onTakeOff(maid, stack);
            Platform.get().postEvent(new MaidBaubleChangeEvent.TakeOff(maid, stack));
            // 如果是可同步，同步删除客户端信息
            if (bauble.syncClient(maid, stack)) {
                SyncBaublePackage msg = SyncBaublePackage.partialDel(maid.getId(), this.getContainerSlot());
                NetworkHandler.sendToNearby(maid, msg);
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
            if (maid.level.isClientSide() || stack.isEmpty()) {
                return;
            }
            IMaidBauble bauble = BaubleManager.getBauble(stack);
            if (bauble == null) {
                return;
            }
            bauble.onPutOn(maid, stack);
            Platform.get().postEvent(new MaidBaubleChangeEvent.PutOn(maid, stack));
            // 如果是可同步，同步客户端信息
            if (bauble.syncClient(maid, stack)) {
                SyncBaublePackage msg = SyncBaublePackage.partialSync(maid.getId(), this.getContainerSlot(), stack);
                NetworkHandler.sendToNearby(maid, msg);
            }
        }
    }
}