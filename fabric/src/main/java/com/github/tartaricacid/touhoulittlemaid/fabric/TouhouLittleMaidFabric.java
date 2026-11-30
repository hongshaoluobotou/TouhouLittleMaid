package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.init.CommonInit;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.fabricmc.api.ModInitializer;

public final class TouhouLittleMaidFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModInfo.LOGGER.info("Touhou Little Maid initializing on {} (development: {})",
                Platform.get().getPlatformName(), Platform.get().isDevelopmentEnvironment());
        // 配置需要在其它类读取配置项之前完成初始化
        com.github.tartaricacid.touhoulittlemaid.config.CommonConfig.init();
        com.github.tartaricacid.touhoulittlemaid.config.ServerConfig.init();
        // 解包内置模型包（女仆/椅子等默认模型），否则客户端没有可渲染的模型
        com.github.tartaricacid.touhoulittlemaid.entity.info.CommonDefaultPack.initCommonDefaultPack();
        CommonInit.bootstrap();
        // 管理器初始化（任务、背包、饰品、扩展发现等）
        CommonInit.commonSetup();
        FabricEntityRegistrations.register();
        FabricCompatRegistrations.register();
        com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat.init();
        FabricNetworkRegistration.registerPayloads();
        FabricServerNetworkHandlers.register();
        // 服务端数据包（颜文字 / 技能）重载监听器
        FabricDataPackReloadListeners.register();
        // 服务端玩家登录事件（离线单人改昵称后的 owner UUID 重映射）
        FabricServerEvents.register();
        // 服务端玩法事件（指令树、实体生命周期、击杀记录、死亡数据、友伤豁免、船上装椅、鞍等）
        FabricGameplayEvents.register();
    }
}
