package com.github.tartaricacid.touhoulittlemaid.platform.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * 带附加数据的菜单工厂。
 *
 * <p>客户端打开界面时，附加数据（例如女仆实体 ID）会随数据包一起到达，用于重建菜单。
 */
@FunctionalInterface
public interface IMenuFactory<T extends AbstractContainerMenu> {
    T create(int windowId, Inventory inventory, RegistryFriendlyByteBuf data);
}
