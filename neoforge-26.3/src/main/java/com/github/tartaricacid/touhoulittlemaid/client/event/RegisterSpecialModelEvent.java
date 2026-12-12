package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.item.ChairItemRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.item.GarageKitItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//#if MC<260400
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
//#endif

@EventBusSubscriber(value = Dist.CLIENT)
public class RegisterSpecialModelEvent {
    @SubscribeEvent
//#if MC<260400
    public static void registerSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(ChairItemRenderer.CHAIR_ITEM_RENDERER, ChairItemRenderer.Unbaked.MAP_CODEC);
        event.register(GarageKitItemRenderer.GARAGE_KIT_ITEM_RENDERER, GarageKitItemRenderer.Unbaked.MAP_CODEC);
    }
//#else
    public static void registerSpecialModelRenderers(RegisterEvent event) {
        if (event.getRegistryKey() == ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE) {
            ClientRegistrations.specialModels();
        }
    }
//#endif
}
