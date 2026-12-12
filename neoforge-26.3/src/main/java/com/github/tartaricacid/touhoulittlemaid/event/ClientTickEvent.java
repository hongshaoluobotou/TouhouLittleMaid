package com.github.tartaricacid.touhoulittlemaid.event;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientTickEvent {
    private static int tickCount;
    private static int refreshRate = 60;

    @SubscribeEvent
    public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event) {
        com.github.tartaricacid.touhoulittlemaid.client.ClientTickCounter.tick();
        com.github.tartaricacid.touhoulittlemaid.client.util.PendingPassengerQueue.processPending();
    }

    public static int getTickCount() {
        return com.github.tartaricacid.touhoulittlemaid.client.ClientTickCounter.getTickCount();
    }

    public static int getRefreshRate() {
        return com.github.tartaricacid.touhoulittlemaid.client.ClientTickCounter.getRefreshRate();
    }
}
