package com.github.tartaricacid.touhoulittlemaid;

import com.github.tartaricacid.touhoulittlemaid.client.NeoForgeClientPacketHandlers;
import com.github.tartaricacid.touhoulittlemaid.platform.neoforge.NeoForgeAttachments;
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.compat.cloth.MenuIntegration;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = TouhouLittleMaid.MOD_ID, dist = Dist.CLIENT)
public class TouhouLittleMaidClient {
    public TouhouLittleMaidClient(IEventBus modEventBus, ModContainer modContainer) {
        this.registerClientOnly();
        this.registerConfigMenu(modContainer);
    }

    private void registerClientOnly() {
        // 这个仅用于客户端，所以不需要在服务端注册
        NeoForgeAttachments.register("gecko_maid", GeckoMaidEntity.TYPE);
        // 公共代码的客户端能力
        com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.set(new com.github.tartaricacid.touhoulittlemaid.client.NeoForgeClientHooks());
        // 客户端数据包处理
        NeoForgeClientPacketHandlers.register();
        // 背包渲染数据
        com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.register(
                com.github.tartaricacid.touhoulittlemaid.entity.backpack.SmallBackpack.ID,
                com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.SmallBackpackRenderData::new);
        com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.register(
                com.github.tartaricacid.touhoulittlemaid.entity.backpack.MiddleBackpack.ID,
                com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.MiddleBackpackRenderData::new);
        com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache.register(
                com.github.tartaricacid.touhoulittlemaid.entity.backpack.BigBackpack.ID,
                com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BigBackpackRenderData::new);
        // 命名牌交互（客户端打开命名界面）
        com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().registerEvent(
                com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.client.input.MaidClientKeyHandler::onInteractMaid);
    }

    private void registerConfigMenu(ModContainer modContainer) {
        ModFileInfo clothConfigInfo = FMLLoader.getCurrent().getLoadingModList().getModFileById(CompatRegistry.CLOTH_CONFIG);
        if (clothConfigInfo != null) {
            MenuIntegration.registerModsPage(modContainer);
        } else {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }
}
