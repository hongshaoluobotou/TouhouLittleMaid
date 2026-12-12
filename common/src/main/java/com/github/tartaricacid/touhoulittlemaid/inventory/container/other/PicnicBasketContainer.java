package com.github.tartaricacid.touhoulittlemaid.inventory.container.other;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.PicnicBasketItemHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class PicnicBasketContainer extends AbstractContainerMenu {
    private final ItemStack basket;
    public static final MenuType<PicnicBasketContainer> TYPE = Platform.get().createMenuType("picnic_basket_container", PicnicBasketContainer::new);

    public PicnicBasketContainer(int id, Inventory inventory, @Nullable RegistryFriendlyByteBuf extraData) {
        super(TYPE, id);
        this.basket = inventory.player.getMainHandItem();
        this.addPicnicInventory(inventory);
        this.addPlayerInventory(inventory);
    }

    private void addPicnicInventory(Inventory inventory) {
        var container = new PicnicBasketItemHandler(inventory.player.getMainHandItem());
        for (int i = 0; i < 9; ++i) {
//#if MC<260400
            this.addSlot(new Slot(container, i, 8 + i * 18, 18));
//#else
            this.addSlot(new Slot(container, i, 8 + i * 18, 18, Slot.Section.CONTAINER));
//#endif
        }
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
//#if MC<260400
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 49 + i * 18));
//#else
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 49 + i * 18, Slot.Section.INVENTORY));
//#endif
            }
        }
        for (int i = 0; i < 9; ++i) {
//#if MC<260400
            this.addSlot(new Slot(inventory, i, 8 + i * 18, 107));
//#else
            this.addSlot(new Slot(inventory, i, 8 + i * 18, 107, Slot.Section.HOTBAR));
//#endif
        }
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput containerInput, Player player) {
        // 禁阻一切对当前手持物品的交互，防止刷物品 bug
        if (slotId == 36 + player.getInventory().getSelectedSlot()) {
            return;
        }
        if (containerInput == ContainerInput.SWAP) {
            return;
        }
        super.clicked(slotId, button, containerInput, player);
    }

    @Override
    @SuppressWarnings("all")
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack output = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            output = stack.copy();

            if (index < 9) {
                if (!this.moveItemStackTo(stack, 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return output;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getMainHandItem() == this.basket && this.basket.is(InitItems.PICNIC_BASKET.get());
    }
}
