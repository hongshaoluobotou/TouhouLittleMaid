package com.github.tartaricacid.touhoulittlemaid.init.registry;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.menu.CuriosContainer;
import com.github.tartaricacid.touhoulittlemaid.init.CommonInit;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * NeoForge 端的事件接线：公共初始化的触发时机，以及需要动态注册的菜单类型。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public final class CommonRegistry {
    @SubscribeEvent
    public static void onSetupEvent(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CommonInit.commonSetup();
            // 可食用方块兼容已在 CommonInit.commonSetup() 内部的冻结前注册（见 MaidEdibleBlockManager.init()）
            com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeVehicleCompat.register();
            com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeShearableCompat.register();
            com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeLadderPredicate.register();
        });
    }

    @SubscribeEvent
    public static void onRegisterEvent(RegisterEvent event) {
        if (event.getRegistry().equals(BuiltInRegistries.MENU)) {
            // Curios 兼容
            if (ModList.get().isLoaded(CompatRegistry.CURIOS)) {
                Identifier id = IdentifierUtil.modLoc("curios_container");
                event.register(BuiltInRegistries.MENU.key(), id, () -> CuriosContainer.TYPE);
            }
        }
    }
}
