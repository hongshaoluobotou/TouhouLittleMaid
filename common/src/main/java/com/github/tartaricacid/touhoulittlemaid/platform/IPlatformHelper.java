package com.github.tartaricacid.touhoulittlemaid.platform;

import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.entity.IEntityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.network.INetworkHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistries;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistryHelper;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

/**
 * 加载器平台抽象。由各加载器模块提供实现，并通过 {@link java.util.ServiceLoader} 加载。
 */
public interface IPlatformHelper {
    /**
     * @return 当前加载器名称，例如 {@code NeoForge}、{@code Fabric}
     */
    String getPlatformName();

    /**
     * @return 加载器自身版本号
     */
    String getPlatformVersion();

    /**
     * 判断指定模组是否已加载
     */
    boolean isModLoaded(String modId);

    /**
     * @return 已加载模组的版本号，未加载时返回空
     */
    Optional<String> getModVersion(String modId);

    /**
     * @return 已加载模组的显示名称，未加载时返回空
     */
    Optional<String> getModName(String modId);

    /**
     * @return 已加载模组的 ID 与显示名称，按显示名称排序
     */
    java.util.List<java.util.Map.Entry<String, String>> getLoadedMods();

    /**
     * 是否处于开发环境（非生产环境）
     */
    boolean isDevelopmentEnvironment();

    /**
     * @return 游戏根目录
     */
    Path getGameDir();

    /**
     * @return 配置文件目录
     */
    Path getConfigDir();

    /**
     * @return 当前加载器的注册辅助实现
     */
    IRegistryHelper getRegistryHelper();

    /**
     * @return 当前加载器的注册表引用
     */
    IRegistries getRegistries();

    /**
     * 创建一个配置构建器。NeoForge 端需要传入 {@code ModConfigSpec.Builder}，Fabric 端忽略该参数。
     *
     * @param nativeBuilder 加载器原生构建器，Fabric 端可为 {@code null}
     */
    IConfigBuilder createConfigBuilder(Object nativeBuilder);

    /**
     * @return 当前运行环境
     */
    EnvType getEnvironmentType();

    /**
     * @return 当前加载器的实体扩展实现
     */
    IEntityHelper getEntityHelper();

    /**
     * 取得模组内部资源路径（仅开发环境可用）
     */
    Optional<Path> getModSourcePath(String modId, String path);

    /**
     * 将当前模组内的目录复制到目标目录（可来自 jar 或开发环境目录）
     *
     * @param sourcePath 模组内相对路径
     * @param targetPath 目标目录
     */
    void copyModFolder(String sourcePath, Path targetPath) throws java.io.IOException;

    /**
     * 扫描所有模组中标注了指定注解的类
     */
    Set<String> getAnnotatedClassNames(Class<?> annotationClass);

    /**
     * @return 当前加载器的网络发送实现
     */
    INetworkHelper getNetworkHelper();

    /**
     * @return 当前加载器的物品容器访问实现
     */
    IItemCapabilityHelper getItemCapabilityHelper();

    /**
     * @return 当前加载器的附加数据实现
     */
    IAttachmentHelper getAttachmentHelper();

    /**
     * 判断是否为加载器提供的假玩家（如机械动力、NeoForge FakePlayer）
     */
    boolean isFakePlayer(net.minecraft.world.entity.player.Player player);

    /**
     * 创建菜单类型。{@code factory} 的附加数据参数为 {@code RegistryFriendlyByteBuf}。
     */
    <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> createMenuType(
            com.github.tartaricacid.touhoulittlemaid.platform.menu.IMenuFactory<T> factory);

    /**
     * 创建菜单类型并指定注册名（Fabric 需要在创建时立即注册）。
     *
     * <p>默认实现忽略 {@code name}，NeoForge 端由 {@code InitContainer} 统一注册。
     */
    default <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> createMenuType(
            String name, com.github.tartaricacid.touhoulittlemaid.platform.menu.IMenuFactory<T> factory) {
        return createMenuType(factory);
    }

    /**
     * 注册软依赖模组的可食用方块兼容（如 Farmers Delight / JMC / Kaleidoscope）。
     *
     * <p>默认空实现（Fabric 端暂未实现）；NeoForge 端通过兼容层补充条目。
     * 必须在可食用方块列表冻结之前调用，否则向不可变列表 {@code add} 会抛 {@link UnsupportedOperationException}。
     *
     * @param registry 可食用方块注册视图（{@code add} 会写入共享的 static 字段）
     */
    default void registerMaidEdibleBlockCompat(
            com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry registry) {
    }


    /**
     * 派发模组自定义事件
     *
     * @return 传入的事件实例，便于链式判断是否被取消
     */
    <T> T postEvent(T event);

    /**
     * 打开带附加数据的菜单
     *
     * @param player    目标玩家
     * @param provider  菜单提供者
     * @param extraData 写入附加数据的方法
     */
    java.util.OptionalInt openMenu(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.MenuProvider provider,
                                   java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraData);

    /**
     * 注册模组自定义事件的监听器
     *
     * @param eventClass 事件类型
     * @param listener   监听器
     */
    <T> void registerEvent(Class<T> eventClass, java.util.function.Consumer<T> listener);

    /**
     * 判断事件类型是否可被取消（NeoForge 需要事件实现 ICancellableEvent 才能取消）
     */
    boolean isCancelableEvent(Class<?> eventClass);
}
