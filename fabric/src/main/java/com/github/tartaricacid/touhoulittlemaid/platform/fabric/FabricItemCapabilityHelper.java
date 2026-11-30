package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Fabric 端的物品容器访问实现。
 *
 * <p>Fabric 的 {@code ItemStorage} 与 vanilla {@link Container} 之间没有直接适配，
 * 这里只处理原版容器（{@link Container}）场景，其它情况返回 {@code null}。
 */
public final class FabricItemCapabilityHelper implements IItemCapabilityHelper {
    @Override
    public Container getEntityContainer(Entity entity, Direction side) {
        return entity instanceof Container container ? container : null;
    }

    @Override
    public Container getBlockContainer(BlockEntity blockEntity, Direction side) {
        if (blockEntity instanceof Container container) {
            return container;
        }
        // TODO 接入 Fabric 的 ItemStorage 查找
        return null;
    }

    @Override
    public Container getItemContainer(ItemStack stack) {
        return null;
    }
}
