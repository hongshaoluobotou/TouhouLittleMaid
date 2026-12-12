package com.github.tartaricacid.touhoulittlemaid.neoforge;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.compat.aquaculture.AquacultureCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.info.CommonDefaultPack;
import com.github.tartaricacid.touhoulittlemaid.init.CommonInit;
import com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeCompatRegistrations;
import com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitAttributeBuiltins;
import com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitEntitiesNeoForge;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.init.InitBrainsNeoForge;
import com.github.tartaricacid.touhoulittlemaid.neoforge.init.InitContainer;
import com.github.tartaricacid.touhoulittlemaid.init.InitCreativeTabs;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataComponent;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.neoforge.NeoForgeAttachments;
import com.github.tartaricacid.touhoulittlemaid.platform.neoforge.NeoForgeConfigs;
import com.github.tartaricacid.touhoulittlemaid.platform.neoforge.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * NeoForge 入口点。
 */
@Mod(TouhouLittleMaid.MOD_ID)
public final class TouhouLittleMaidNeoForge {
    public TouhouLittleMaidNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        // 兼容项需要在公共管理器初始化之前挂载
        NeoForgeCompatRegistrations.register();
        // 先触发公共注册类的静态初始化（附加数据在构建时收集），再统一提交到模组总线
        CommonInit.bootstrap();
        // 附加数据需要在模组总线上注册
        NeoForgeAttachments.registerAll(modEventBus);
        ((NeoForgePlatformHelper) Platform.get()).neoForgeRegistryHelper().registerAll(modEventBus);

        initRegister(modEventBus);
        registerConfiguration(modContainer);
        CommonDefaultPack.initCommonDefaultPack();
        AquacultureCompat.init(modEventBus);
    }

    private static void initRegister(IEventBus eventBus) {
        InitAttributeBuiltins.register();
        InitBrainsNeoForge.register(eventBus);
        InitEntitiesNeoForge.registerSerializers(eventBus);




        InitContainer.CONTAINER_TYPE.register(eventBus);



    }

    private static void registerConfiguration(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgeConfigs.local());
        modContainer.registerConfig(ModConfig.Type.SYNCED, NeoForgeConfigs.synced());
    }
}
