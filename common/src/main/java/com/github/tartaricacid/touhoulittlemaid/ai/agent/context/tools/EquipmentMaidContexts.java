package com.github.tartaricacid.touhoulittlemaid.ai.agent.context.tools;

import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.AbstractMaidContext;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.GameContextRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.Lists;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.papi.StringConstant.*;

public final class EquipmentMaidContexts {
    public static final String CATEGORY = "equipment";
    private static final String SUMMARY = "Held items, backpack inventory, and equipped armor.";

    public static void registerAll(GameContextRegister register) {
        register.registerCategory(CATEGORY, SUMMARY, false);
        register.registerContext(CATEGORY, new MainHandItemContext());
        register.registerContext(CATEGORY, new OffHandItemContext());
        register.registerContext(CATEGORY, new InventoryItemsContext());
        register.registerContext(CATEGORY, new ArmorItemsContext());
    }

    private static final class MainHandItemContext extends AbstractMaidContext {
        private MainHandItemContext() {
            super("mainhand_item", "Main-hand item");
        }

        @Override
        public String getValue(EntityMaid maid) {
            return FieldContextHelper.formatMaidSlot(maid, EquipmentSlot.MAINHAND);
        }
    }

    private static final class OffHandItemContext extends AbstractMaidContext {
        private OffHandItemContext() {
            super("offhand_item", "Off-hand item");
        }

        @Override
        public String getValue(EntityMaid maid) {
            return FieldContextHelper.formatMaidSlot(maid, EquipmentSlot.OFFHAND);
        }
    }

    private static final class InventoryItemsContext extends AbstractMaidContext {
        private InventoryItemsContext() {
            super("inventory_items", "Backpack items");
        }

        @Override
        public String getValue(EntityMaid maid) {
            List<String> names = Lists.newArrayList();
            var backpack = maid.getAvailableBackpackInv();
            for (int i = 0; i < backpack.getContainerSize(); i++) {
                ItemStack stack = backpack.getItem(i);
                if (!stack.isEmpty()) {
                    names.add(FieldContextHelper.formatItem(stack));
                }
            }
            if (names.isEmpty()) {
                return EMPTY;
            }
            return StringUtils.join(names, LIST_SEPARATORS);
        }
    }

    private static final class ArmorItemsContext extends AbstractMaidContext {
        private ArmorItemsContext() {
            super("armor_items", "Equipped armor");
        }

        @Override
        public String getValue(EntityMaid maid) {
            List<String> names = Lists.newArrayList();
            var armor = maid.getArmorInvWrapper();
            for (int i = 0; i < armor.getContainerSize(); i++) {
                ItemStack stack = armor.getItem(i);
                if (!stack.isEmpty()) {
                    names.add(FieldContextHelper.formatItem(stack));
                }
            }
            if (names.isEmpty()) {
                return EMPTY;
            }
            return StringUtils.join(names, LIST_SEPARATORS);
        }
    }
}
