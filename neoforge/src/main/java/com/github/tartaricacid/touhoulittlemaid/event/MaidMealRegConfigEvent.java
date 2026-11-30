package com.github.tartaricacid.touhoulittlemaid.event;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;

/**
 * NeoForge 端的配置加载监听：在通用配置加载完成后重建女仆禁食正则列表。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public final class MaidMealRegConfigEvent {
    private static final String CONFIG_NAME = TouhouLittleMaid.MOD_ID + "-common.toml";

    private MaidMealRegConfigEvent() {
    }

    @SubscribeEvent
    public static void onEvent(ModConfigEvent.Loading event) {
        if (CONFIG_NAME.equals(event.getConfig().getFileName())) {
            MaidMealRegexCache.reload();
        }
    }
}
