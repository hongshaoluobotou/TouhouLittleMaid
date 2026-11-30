package com.github.tartaricacid.touhoulittlemaid.platform.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * 以女仆实体 ID 作为附加数据的菜单提供者。
 *
 * <p>女仆主界面、背包、饰品栏、任务配置等界面都只需要一个实体 ID，
 * 因此统一用这个类替代各处重复的匿名 {@code MenuProvider}。
 */
public final class EntityIdMenuProvider implements IMaidMenuProvider {
    private final Component displayName;
    private final int entityId;
    private final Factory factory;

    public EntityIdMenuProvider(Component displayName, int entityId, Factory factory) {
        this.displayName = displayName;
        this.entityId = entityId;
        this.factory = factory;
    }

    @Override
    public Component getDisplayName() {
        return this.displayName;
    }

    @Override
    public void writeExtraData(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return this.factory.create(windowId, inventory, this.entityId);
    }

    /**
     * 依据窗口 ID、玩家物品栏和实体 ID 创建菜单
     */
    @FunctionalInterface
    public interface Factory {
        AbstractContainerMenu create(int windowId, Inventory inventory, int entityId);
    }
}
