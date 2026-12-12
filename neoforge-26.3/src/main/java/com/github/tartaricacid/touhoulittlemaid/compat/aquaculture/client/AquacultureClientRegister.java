package com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.client;

import com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.entity.AquacultureFishingHook;
import net.neoforged.bus.api.SubscribeEvent;
//#if MC<260400
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
//#endif

public class AquacultureClientRegister {
    @SubscribeEvent
//#if MC<260400
    public void onEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AquacultureFishingHook.TYPE, AquacultureFishingHookRenderer::new);
    }
//#else
    public void onEntityRenderers(RegisterEvent event) {
        if (event.getRegistryKey() == ClientRegistries.ENTITY_RENDERER) {
            ClientRegistrations.entity(AquacultureFishingHook.TYPE, AquacultureFishingHookRenderer::new);
        }
    }
//#endif
}
