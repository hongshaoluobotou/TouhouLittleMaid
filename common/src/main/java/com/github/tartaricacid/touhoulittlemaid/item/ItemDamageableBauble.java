package com.github.tartaricacid.touhoulittlemaid.item;

import com.github.tartaricacid.touhoulittlemaid.datagen.tag.MaidItemTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class ItemDamageableBauble extends Item {
    public ItemDamageableBauble(Identifier id, int durability) {
        super((new Properties())
                .setId(ResourceKey.create(Registries.ITEM, id))
                .durability(durability));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    /**
     * 判断物品是否可以接受该附魔。
     *
     * <p>原版没有对应的可覆写方法，加载器侧在附魔应用前调用本方法。
     *
     * @param stack       目标物品
     * @param enchantment 待应用的附魔
     * @return 不允许时返回 {@code false}
     */
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.MENDING) && stack.is(MaidItemTags.MAID_MENDING_BLOCKLIST_ITEM)) {
            return false;
        }
        if (enchantment.is(Enchantments.VANISHING_CURSE) && stack.is(MaidItemTags.MAID_VANISHING_BLOCKLIST_ITEM)) {
            return false;
        }
        return true;
    }
}
