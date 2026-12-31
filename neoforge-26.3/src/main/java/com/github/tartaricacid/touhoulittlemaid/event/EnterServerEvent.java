package com.github.tartaricacid.touhoulittlemaid.event;


import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarriedChatBubbles;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.util.OwnerUuidRemapper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber
public final class EnterServerEvent {
    @SubscribeEvent
    public static void onAttachCapabilityEvent(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            // 必须先处理改名重映射：它会把旧身份已完成的一次性奖励进度迁移到新 UUID，
            // 之后这里的触发器才会是空操作，避免每次改名都重复发放魂符。
            OwnerUuidRemapper.remapOnLogin(serverPlayer.level().getServer(), serverPlayer);
            InitTrigger.GIVE_SMART_SLAB_CONFIG.get().trigger(serverPlayer);
            InitTrigger.GIVE_PATCHOULI_BOOK_CONFIG.get().trigger(serverPlayer);
            CarriedChatBubbles.onLogin(serverPlayer);
        }
    }
}
