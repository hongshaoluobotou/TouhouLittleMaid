package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.platform.IPlatformHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.EnvType;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.entity.IEntityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.network.INetworkHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistries;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistryHelper;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

public final class FabricPlatformHelper implements IPlatformHelper {
    private final FabricRegistryHelper registryHelper = new FabricRegistryHelper();
    private final IRegistries registries = new FabricRegistriesHelper();
    private final FabricEntityHelper entityHelper = new FabricEntityHelper();
    private final FabricNetworkHelper networkHelper = new FabricNetworkHelper();
    private final FabricItemCapabilityHelper itemCapabilityHelper = new FabricItemCapabilityHelper();
    private final FabricAttachmentHelper attachmentHelper = new FabricAttachmentHelper();

    @Override
    public IRegistryHelper getRegistryHelper() {
        return this.registryHelper;
    }

    @Override
    public IRegistries getRegistries() {
        return this.registries;
    }

    @Override
    public IConfigBuilder createConfigBuilder(Object nativeBuilder) {
        return new FabricConfigBuilder();
    }

    @Override
    public EnvType getEnvironmentType() {
        return FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT
                ? EnvType.CLIENT : EnvType.SERVER;
    }

    @Override
    public IEntityHelper getEntityHelper() {
        return this.entityHelper;
    }

    @Override
    public Optional<Path> getModSourcePath(String modId, String path) {
        return FabricModResources.getSourcePath(path);
    }

    @Override
    public void copyModFolder(String sourcePath, Path targetPath) throws java.io.IOException {
        FabricModResources.copyFolder(sourcePath, targetPath);
    }

    @Override
    public Set<String> getAnnotatedClassNames(Class<?> annotationClass) {
        return FabricModResources.getAnnotatedClassNames(annotationClass);
    }

    @Override
    public INetworkHelper getNetworkHelper() {
        return this.networkHelper;
    }

    @Override
    public IItemCapabilityHelper getItemCapabilityHelper() {
        return this.itemCapabilityHelper;
    }

    @Override
    public IAttachmentHelper getAttachmentHelper() {
        return this.attachmentHelper;
    }

    @Override
    public <T> T postEvent(T event) {
        return FabricEventDispatcher.post(event);
    }

    @Override
    public java.util.OptionalInt openMenu(net.minecraft.server.level.ServerPlayer player,
                                          net.minecraft.world.MenuProvider provider,
                                          java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraData) {
        // Fabric 的扩展菜单必须以 ExtendedMenuProvider 打开，否则服务端会抛出 IllegalArgumentException
        return player.openMenu(com.github.tartaricacid.touhoulittlemaid.platform.fabric.menu.FabricMenuProviderAdapter
                .wrap(provider, extraData));
    }

    @Override
    public <T> void registerEvent(Class<T> eventClass, java.util.function.Consumer<T> listener) {
        FabricEventDispatcher.register(eventClass, listener);
    }

    @Override
    public boolean isCancelableEvent(Class<?> eventClass) {
        return false;
    }

    @Override
    public boolean isFakePlayer(net.minecraft.world.entity.player.Player player) {
        // 只拦 Fabric API 的 FakePlayer（自动化假人）；carpet 的假人是 ServerPlayer，
        // 不是 FakePlayer，不受影响，仍可像真人一样交互 / 驯服女仆。
        return player instanceof net.fabricmc.fabric.api.entity.FakePlayer;
    }



    @Override
    public <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> createMenuType(
            String name, com.github.tartaricacid.touhoulittlemaid.platform.menu.IMenuFactory<T> factory) {
        var type = createMenuType(factory);
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.MENU,
                net.minecraft.resources.Identifier.fromNamespaceAndPath(com.github.tartaricacid.touhoulittlemaid.ModInfo.MOD_ID, name), type);
        return type;
    }

    @Override
    public <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> createMenuType(
            com.github.tartaricacid.touhoulittlemaid.platform.menu.IMenuFactory<T> factory) {
        // Fabric 使用带附加数据的菜单类型：附加数据以字节数组传输，客户端再包装为 RegistryFriendlyByteBuf
        return new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(
                (containerId, inventory, data) -> {
                    var buffer = com.github.tartaricacid.touhoulittlemaid.platform.fabric.menu.FabricMenuProviderAdapter
                            .reopen(inventory.player, data);
                    try {
                        return factory.create(containerId, inventory, buffer);
                    } finally {
                        buffer.release();
                    }
                },
                com.github.tartaricacid.touhoulittlemaid.platform.fabric.menu.FabricMenuProviderAdapter.EXTRA_DATA_CODEC);
    }

    @Override
    public void registerMaidEdibleBlockCompat(
            com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry registry) {
        // Farmer's Delight 软兼容：仅当对应模组已加载时才注册，未装则跳过。
        // 依赖经 fabric/build.gradle 的 compileOnly 引入，仅参与编译、不打包进产物。
        com.github.tartaricacid.touhoulittlemaid.fabric.compat.edible.FabricEdibleCompat.register(registry);
    }

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public String getPlatformVersion() {
        return FabricLoader.getInstance().getModContainer("fabricloader")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public java.util.Optional<String> getModVersion(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
    }

    @Override
    public java.util.Optional<String> getModName(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
                .map(container -> container.getMetadata().getName());
    }

    @Override
    public java.util.List<java.util.Map.Entry<String, String>> getLoadedMods() {
        java.util.List<java.util.Map.Entry<String, String>> result = new java.util.ArrayList<>();
        FabricLoader.getInstance().getAllMods().forEach(container -> result.add(
                new java.util.AbstractMap.SimpleImmutableEntry<>(container.getMetadata().getId(),
                        container.getMetadata().getName())));
        return result;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getGameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
