package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.platform.IPlatformHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.EnvType;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigBuilder;
import com.github.tartaricacid.touhoulittlemaid.platform.entity.IEntityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.item.IItemCapabilityHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.network.INetworkHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistries;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistryHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

public final class NeoForgePlatformHelper implements IPlatformHelper {
    private final NeoForgeRegistryHelper registryHelper = new NeoForgeRegistryHelper();
    private final IRegistries registries = new NeoForgeRegistriesHelper(this.registryHelper);
    private final NeoForgeEntityHelper entityHelper = new NeoForgeEntityHelper();
    private final NeoForgeNetworkHelper networkHelper = new NeoForgeNetworkHelper();
    private final NeoForgeItemCapabilityHelper itemCapabilityHelper = new NeoForgeItemCapabilityHelper();
    private final NeoForgeAttachmentHelper attachmentHelper = new NeoForgeAttachmentHelper();

    @Override
    public IRegistryHelper getRegistryHelper() {
        return this.registryHelper;
    }

    /**
     * @return 具体实现，供 NeoForge 入口点在模组总线上统一提交注册
     */
    public NeoForgeRegistryHelper neoForgeRegistryHelper() {
        return this.registryHelper;
    }

    @Override
    public IRegistries getRegistries() {
        return this.registries;
    }

    @Override
    public IConfigBuilder createConfigBuilder(Object nativeBuilder) {
        if (nativeBuilder instanceof ModConfigSpec.Builder builder) {
            return new NeoForgeConfigBuilder(builder);
        }
        throw new IllegalArgumentException("NeoForge 配置构建器需要 ModConfigSpec.Builder");
    }

    @Override
    public EnvType getEnvironmentType() {
        return FMLEnvironment.getDist() == Dist.CLIENT ? EnvType.CLIENT : EnvType.SERVER;
    }

    @Override
    public IEntityHelper getEntityHelper() {
        return this.entityHelper;
    }

    @Override
    public Optional<Path> getModSourcePath(String modId, String path) {
        return NeoForgeModResources.getSourcePath(path);
    }

    @Override
    public void copyModFolder(String sourcePath, Path targetPath) throws java.io.IOException {
        NeoForgeModResources.copyFolder(sourcePath, targetPath);
    }

    @Override
    public Set<String> getAnnotatedClassNames(Class<?> annotationClass) {
        return NeoForgeModResources.getAnnotatedClassNames(annotationClass);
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
        if (event instanceof com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent maidEvent) {
            // 中立事件：包装后投递到事件总线，并回同步取消状态
            com.github.tartaricacid.touhoulittlemaid.event.MaidEventBridge bridge =
                    new com.github.tartaricacid.touhoulittlemaid.event.MaidEventBridge(maidEvent);
            NeoForge.EVENT_BUS.post(bridge);
            bridge.syncBack();
            return event;
        }
        NeoForge.EVENT_BUS.post((net.neoforged.bus.api.Event) event);
        return event;
    }

    @Override
    public java.util.OptionalInt openMenu(net.minecraft.server.level.ServerPlayer player,
                                          net.minecraft.world.MenuProvider provider,
                                          java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraData) {
//#if MC<260400
        return player.openMenu(provider, extraData);
//#else
        return player.openMenu(new net.minecraft.world.SimpleMenuProvider(provider::createMenu, provider.getDisplayName()) {
            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return provider.shouldTriggerClientSideContainerClosingOnOpen();
            }

            @Override
            public void writeClientSideData(net.minecraft.server.level.ServerPlayer owner,
                                            net.minecraft.world.inventory.AbstractContainerMenu menu,
                                            net.minecraft.network.RegistryFriendlyByteBuf buffer) {
                provider.writeClientSideData(owner, menu, buffer);
                extraData.accept(buffer);
            }
        });
//#endif
    }

    @Override
    public <T> void registerEvent(Class<T> eventClass, java.util.function.Consumer<T> listener) {
        // NeoForge 端的监听通过 MaidEventBridge 在事件总线上订阅
        com.github.tartaricacid.touhoulittlemaid.event.MaidEventBusRegistry.register(eventClass, listener);
    }

    @Override
    public boolean isCancelableEvent(Class<?> eventClass) {
        return net.neoforged.bus.api.ICancellableEvent.class.isAssignableFrom(eventClass);
    }

    @Override
    public boolean isFakePlayer(net.minecraft.world.entity.player.Player player) {
        return player instanceof net.neoforged.neoforge.common.util.FakePlayer;
    }



    @Override
    public <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> createMenuType(
            com.github.tartaricacid.touhoulittlemaid.platform.menu.IMenuFactory<T> factory) {
        return net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(factory::create);
    }

    @Override
    public void registerMaidEdibleBlockCompat(
            com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry registry) {
        com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeEdibleCompat.register(registry);
    }

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public String getPlatformVersion() {
        return net.neoforged.neoforge.common.NeoForgeVersion.getVersion();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Optional<String> getModVersion(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString());
    }

    @Override
    public Optional<String> getModName(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getDisplayName());
    }

    @Override
    public java.util.List<java.util.Map.Entry<String, String>> getLoadedMods() {
        java.util.List<java.util.Map.Entry<String, String>> result = new java.util.ArrayList<>();
        ModList.get().getMods().forEach(info -> result.add(
                new java.util.AbstractMap.SimpleImmutableEntry<>(info.getModId(), info.getDisplayName())));
        return result;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public Path getGameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }
}
