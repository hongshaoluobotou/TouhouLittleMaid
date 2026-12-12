package com.github.tartaricacid.touhoulittlemaid.platform.fabric.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.function.Consumer;

/**
 * Fabric 扩展菜单的适配工具。
 *
 * <p>附加数据统一以「字节数组」形式传输：服务端用 {@link RegistryFriendlyByteBuf} 写出后转成字节数组，
 * 客户端再用玩家所在的注册表重新包装成 {@link RegistryFriendlyByteBuf} 交给菜单工厂。
 * 不能直接把缓冲区当作附加数据，否则解码时不会消费内容，数据包会残留多余字节。
 */
public final class FabricMenuProviderAdapter {
    /**
     * 附加数据的传输格式：长度前缀的字节数组
     */
    public static final StreamCodec<RegistryFriendlyByteBuf, byte[]> EXTRA_DATA_CODEC =
            StreamCodec.of(
                    (buffer, bytes) -> buffer.writeByteArray(bytes),
                    (buffer) -> buffer.readByteArray());

    private FabricMenuProviderAdapter() {
    }

    /**
     * 把原始菜单提供者包装为 Fabric 的扩展菜单提供者
     *
     * @param provider  原始菜单提供者
     * @param extraData 写入附加数据的逻辑
     */
    public static ExtendedMenuProvider<byte[]> wrap(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) {
        return new ExtendedMenuProvider<>() {
            @Override
            public byte[] getScreenOpeningData(net.minecraft.server.level.ServerPlayer player) {
                return writeExtraData(player, extraData);
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                return provider.createMenu(containerId, inventory, player);
            }
        };
    }

    /**
     * 写出附加数据并转为字节数组
     */
    public static byte[] writeExtraData(net.minecraft.server.level.ServerPlayer player,
                                       Consumer<RegistryFriendlyByteBuf> extraData) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        try {
            extraData.accept(buffer);
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }

    /**
     * 把客户端收到的字节数组还原为带注册表的缓冲区
     */
    public static RegistryFriendlyByteBuf reopen(Player player, byte[] data) {
        return new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), player.level().registryAccess());
    }
}
