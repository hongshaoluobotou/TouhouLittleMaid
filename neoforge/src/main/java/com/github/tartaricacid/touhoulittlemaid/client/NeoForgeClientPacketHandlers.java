package com.github.tartaricacid.touhoulittlemaid.client;

import com.github.tartaricacid.touhoulittlemaid.platform.network.ClientPacketHandlers;

/**
 * NeoForge 客户端数据包代理注册入口。
 *
 * <p>清单与注册逻辑下沉到公共 {@link ClientPacketHandlers#registerDefaultHandlers()}（双端共用），
 * 此处仅保留加载器侧入口方法，避免在 Fabric/NeoForge 两端重复维护同一份代理清单。
 */
public final class NeoForgeClientPacketHandlers {
    private NeoForgeClientPacketHandlers() {
    }

    public static void register() {
        ClientPacketHandlers.registerDefaultHandlers();
    }
}
