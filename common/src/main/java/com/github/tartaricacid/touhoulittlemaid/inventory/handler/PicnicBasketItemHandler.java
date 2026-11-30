package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import com.github.tartaricacid.touhoulittlemaid.inventory.ItemStackContainer;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * 野餐篮的物品栏，只允许放入食物
 */
public class PicnicBasketItemHandler extends ItemStackContainer {
    public static final int PICNIC_BASKET_SIZE = 9;

    public PicnicBasketItemHandler() {
        super(PICNIC_BASKET_SIZE);
    }

    /**
     * 绑定到手持的野餐篮物品，变更自动写回物品的 {@code minecraft:container} 组件。
     */
    public PicnicBasketItemHandler(ItemStack stack) {
        super(PICNIC_BASKET_SIZE);
        this.stack = stack;
        // 构造期回读不写回：loadContainerFromComponent 会触发 setChanged，但此时 this.stack 已就绪，
        // 为避免无意义回写，这里在回读完成后再开启写回开关。
        ItemsUtil.loadContainerFromComponent(this, stack);
        this.saveOnChange = true;
    }

    private ItemStack stack;
    private boolean saveOnChange = false;

    @Override
    public void setChanged() {
        super.setChanged();
        if (saveOnChange && this.stack != null) {
            ItemsUtil.saveContainerToComponent(this, this.stack);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.FOOD);
    }
}
