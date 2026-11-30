package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.*;

import java.net.URI;

public class PlayerLoggedInNotice {
    private static boolean notFirst = false;

    /**
     * 玩家进入世界时提示缺少帕秋莉手册
     */
    public static void onPlayerJoin(net.minecraft.world.entity.player.Player player) {
        boolean missingPatchouli = !com.github.tartaricacid.touhoulittlemaid.platform.Platform.get()
                .isModLoaded(CompatMods.PATCHOULI);
        if (notFirst) {
            return;
        }
        if (missingPatchouli) {
            MutableComponent title = Component.translatable("message.touhou_little_maid.missing_patchouli.title")
                    .withStyle(style -> style.withColor(ChatFormatting.GREEN).withBold(true));
            ClickEvent clickEvent = new ClickEvent.OpenUrl(URI.create(I18n.get("message.touhou_little_maid.missing_patchouli.url")));
            HoverEvent hoverEvent = new HoverEvent.ShowText(Component.translatable("message.touhou_little_maid.missing_patchouli.url"));
            MutableComponent base = Component.translatable("message.touhou_little_maid.missing_patchouli.click_here")
                    .withStyle(style -> style.withColor(ChatFormatting.GOLD).withBold(false).withUnderlined(true).withClickEvent(clickEvent).withHoverEvent(hoverEvent));
            player.sendSystemMessage(title.append(CommonComponents.SPACE).append(base));
        }
        notFirst = true;
    }
}
