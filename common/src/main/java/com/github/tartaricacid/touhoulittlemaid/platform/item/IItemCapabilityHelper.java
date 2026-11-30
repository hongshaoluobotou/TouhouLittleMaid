package com.github.tartaricacid.touhoulittlemaid.platform.item;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 跨加载器的物品容器访问抽象。
 *
 * <p>NeoForge 使用 Transfer API / Capability，Fabric 使用 transfer API / {@code ItemStorage}。
 * 公共代码只依赖 vanilla {@link Container} 视图。
 */
public interface IItemCapabilityHelper {
    default boolean canShear(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.ShearsItem;
    }

    default boolean canCastFishingRod(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.FishingRodItem;
    }

    /**
     * 取得实体的物品容器视图
     *
     * @param side 访问方向，可为 {@code null}
     */
    Container getEntityContainer(Entity entity, Direction side);

    /**
     * 取得方块实体的物品容器视图
     *
     * @param side 访问方向，可为 {@code null}
     */
    Container getBlockContainer(BlockEntity blockEntity, Direction side);

    /**
     * 取得物品堆所代表的容器视图（例如背包物品）
     */
    Container getItemContainer(ItemStack stack);
}
