package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.datapack.resources.KaomojiDataReloadListener;
import com.github.tartaricacid.touhoulittlemaid.datapack.resources.SkillsDataReloadListener;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;

/**
 * Fabric 端服务端数据包（{@link PackType#SERVER_DATA}）重载监听器注册。
 *
 * <p>NeoForge 通过 {@code AddServerReloadListenersEvent} 在
 * {@code init/registry/DatapackRegistry} 注册颜文字与技能数据监听器；Fabric 使用 Fabric API
 * 的 {@link ResourceLoader#get(PackType)} + {@link ResourceLoader#registerReloadListener} 等价实现，
 * 以在服务器数据包重载时加载 {@code KaomojiData} 与 {@code SkillLoader}。
 */
public final class FabricDataPackReloadListeners {
    private FabricDataPackReloadListeners() {
    }

    public static void register() {
        ResourceLoader loader = ResourceLoader.get(PackType.SERVER_DATA);
        loader.registerReloadListener(IdentifierUtil.modLoc("kaomoji"), new KaomojiDataReloadListener());
        loader.registerReloadListener(IdentifierUtil.modLoc("skill"), new SkillsDataReloadListener());
    }
}
