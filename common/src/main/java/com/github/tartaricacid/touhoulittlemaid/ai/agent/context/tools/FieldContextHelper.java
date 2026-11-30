package com.github.tartaricacid.touhoulittlemaid.ai.agent.context.tools;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import static com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.papi.StringConstant.*;

/**
 * 女仆/玩家上下文项共用的字段读取与格式化辅助。
 * <p>
 * 多个上下文类都把 "{@code ItemStack → 名称x数量}" 或 "读取 owner 字段" 的样板逻辑复制了一遍，
 * 这里集中实现，既消除重复，也保证格式化口径（{@code ITEM_AND_COUNT_FORMAT}）一致。
 */
public final class FieldContextHelper {
    private FieldContextHelper() {
    }

    /**
     * 把物品栈格式化为 {@code 名称x数量}；空气物品返回 {@link StringConstant#EMPTY}。
     */
    public static String formatItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        return ITEM_AND_COUNT_FORMAT.formatted(stack.getDisplayName().getString(), stack.getCount());
    }

    /**
     * 读取女仆指定装备槽的物品并格式化；空气物品返回 {@link StringConstant#EMPTY}。
     */
    public static String formatMaidSlot(EntityMaid maid, EquipmentSlot slot) {
        return formatItem(maid.getItemBySlot(slot));
    }

    /**
     * 读取玩家指定装备槽的物品并格式化；空气或玩家为空时返回 {@link StringConstant#EMPTY}。
     */
    public static String formatOwnerSlot(LivingEntity owner, EquipmentSlot slot) {
        if (owner == null) {
            return EMPTY;
        }
        return formatItem(owner.getItemBySlot(slot));
    }
}
