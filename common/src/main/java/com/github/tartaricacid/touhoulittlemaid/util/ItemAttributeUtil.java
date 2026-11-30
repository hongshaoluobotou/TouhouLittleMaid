package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 物品属性修饰符工具。
 */
public final class ItemAttributeUtil {
    private ItemAttributeUtil() {
    }

    /**
     * 判断物品是否带有攻击伤害修饰符（即是否能作为近战武器）
     */
    public static boolean hasAttackDamage(ItemStack stack) {
        AtomicBoolean found = new AtomicBoolean(false);
        stack.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                (Holder<Attribute> attribute, AttributeModifier modifier) -> {
                    if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
                        found.set(true);
                    }
                });
        return found.get();
    }
}
