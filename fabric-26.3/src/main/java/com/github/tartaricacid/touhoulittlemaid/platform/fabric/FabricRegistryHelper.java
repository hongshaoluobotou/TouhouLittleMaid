package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.IRegistryHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
//#if MC<260400
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
//#else
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.resources.ResourceKey;
//#endif
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabric 端的注册辅助实现。注册在调用时立即生效，因此必须在 {@code onInitialize} 期间完成。
 */
public final class FabricRegistryHelper implements IRegistryHelper {
    @Override
    public <T> RegistryObject<T> register(Registry<T> registry, String name, Supplier<T> factory) {
        return register(registry, name, id -> factory.get());
    }

    @Override
    public <T> RegistryObject<T> register(Registry<T> registry, String name, Function<Identifier, T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, name);
        T value;
        if (registry == BuiltInRegistries.POINT_OF_INTEREST_TYPE) {
            // 关键修复：Fabric 不会像 NeoForge 那样在注册 PoiType 时自动把方块状态写入
            // PoiTypes.TYPE_BY_STATE，而 ServerLevel.updatePOIOnBlockStateChange 正是靠这张表
            // 在放置方块时建立 POI 记录。若只用 Registry.register，模组方块的 POI 记录永远为空，
            // 导致女仆在 Fabric 端找不到棋盘/床/餐桌等（寻路落座全部失效）。
            // 必须用 PoiHelper.register 来注册，它会同时填充该表（内部调用 PoiTypes.register）。
            @SuppressWarnings("unchecked")
            PoiType poi = (PoiType) factory.apply(id);
//#if MC<260400
            value = (T) PoiHelper.register(id, poi.maxTickets(), poi.validRange(), poi.matchingStates());
//#else
            value = (T) PoiTypes.register(ResourceKey.create(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE, id),
                    poi.matchingStates(), poi.maxTickets(), poi.validRange()).value();
//#endif
        } else {
            value = factory.apply(id);
            Registry.register(registry, id, value);
        }
        return new FabricRegistryObject<>(registry, id, value);
    }
}
