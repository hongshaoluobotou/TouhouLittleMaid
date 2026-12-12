package com.github.tartaricacid.touhoulittlemaid.client.init;

import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.backpack.*;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.config.MaidConfigContainerGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.AttackTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.DefaultMaidTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.PicnicBasketContainerScreen;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.WirelessIOContainerGui;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.client.CuriosCompatClient;
import com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
//#if MC<260400
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
//#endif

@EventBusSubscriber(value = Dist.CLIENT)
public final class InitContainerGui {
    @SubscribeEvent
//#if MC<260400
    public static void clientSetup(RegisterMenuScreensEvent event) {
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_EMPTY_BACKPACK_CONTAINER.get(), EmptyBackpackContainerScreen::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_SMALL_BACKPACK_CONTAINER.get(), SmallBackpackContainerScreen::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_MIDDLE_BACKPACK_CONTAINER.get(), MiddleBackpackContainerScreen::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_BIG_BACKPACK_CONTAINER.get(), BigBackpackContainerScreen::new);

        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_BAUBLE_CONTAINER.get(), BaubleContainerScreen::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.MAID_CONFIG_CONTAINER.get(), MaidConfigContainerGui::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.WIRELESS_IO_CONTAINER.get(), WirelessIOContainerGui::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.PICNIC_BASKET_CONTAINER.get(), PicnicBasketContainerScreen::new);

        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.DEFAULT_MAIK_TASK_CONFIG.get(), DefaultMaidTaskConfigGui::new);
        event.register(com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer.ATTACK_TASK_CONFIG.get(), AttackTaskConfigGui::new);

        // Curios 兼容
        if (ModList.get().isLoaded(CompatRegistry.CURIOS)) {
            CuriosCompatClient.registerScreen(event);
        }
    }
//#else
    public static void clientSetup(RegisterEvent event) {
        if (event.getRegistryKey() == ClientRegistries.MENU_SCREEN) {
            ClientRegistrations.screens();
            if (ModList.get().isLoaded(CompatRegistry.CURIOS)) {
                CuriosCompatClient.registerScreen();
            }
        }
    }
//#endif
}
