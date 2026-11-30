package com.github.tartaricacid.touhoulittlemaid.platform.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;

/**
 * 带附加数据的菜单提供者（加载器无关的简化版扩展菜单）。
 *
 * <p>{@link #createMenu(int, Player)} 用于发送打开界面的数据包，
 * {@link #writeExtraData(RegistryFriendlyByteBuf)} 写入客户端重建菜单所需的附加数据。
 * 各加载器自行把它适配为原生接口（NeoForge 的 {@code IOpenMenuData}、Fabric 的 {@code ExtendedMenuProvider}）。
 */
public interface IMaidMenuProvider extends MenuProvider {
    /**
     * 写入附加数据
     */
    void writeExtraData(RegistryFriendlyByteBuf buffer);

    /**
     * Fabric 端实现：附加数据的类型就是原始缓冲区
     */
    default RegistryFriendlyByteBuf toOpeningData(ServerPlayer player) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                io.netty.buffer.Unpooled.buffer(), player.registryAccess());
        writeExtraData(buffer);
        return buffer;
    }

    /**
     * 界面标题，默认提供女仆背包的通用标题
     */
    @Override
    Component getDisplayName();
}
