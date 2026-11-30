package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class AddInformationEvent {
    /**
     * 给饰品与背包物品追加说明文本
     *
     * @param tooltips 待追加的提示列表
     */
    public static void appendTooltips(ItemStack stack, java.util.List<Component> tooltips) {
        if (stack.isEmpty()) {
            return;
        }
        if (BaubleManager.getBauble(stack) != null) {
            tooltips.add(Component.literal(" "));
            tooltips.add(Component.translatable("tooltips.touhou_little_maid.bauble.desc"));
            tooltips.add(Component.translatable("tooltips.touhou_little_maid.bauble.usage").withStyle(ChatFormatting.GRAY));
        }
        if (BackpackManager.findBackpack(stack).isPresent()) {
            tooltips.add(Component.literal(" "));
            tooltips.add(Component.translatable("tooltips.touhou_little_maid.backpack.desc"));
            tooltips.add(Component.translatable("tooltips.touhou_little_maid.backpack.usage").withStyle(ChatFormatting.GRAY));
        }
    }
}
