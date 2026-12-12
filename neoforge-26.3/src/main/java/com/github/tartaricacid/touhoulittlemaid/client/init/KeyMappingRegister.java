package com.github.tartaricacid.touhoulittlemaid.client.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.input.MaidKeyMappings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = TouhouLittleMaid.MOD_ID)
public class KeyMappingRegister {
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        // 注册统一按键分类与按键（common 侧定义，控制设置里可重绑定）
        event.registerCategory(MaidKeyMappings.MAID_CATEGORY);

        event.register(MaidKeyMappings.STT_CHAT_KEY);
        event.register(MaidKeyMappings.DISMOUNT_KEY);
    }
}
