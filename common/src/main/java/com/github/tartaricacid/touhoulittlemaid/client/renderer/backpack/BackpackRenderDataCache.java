package com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack;

import com.github.tartaricacid.touhoulittlemaid.api.backpack.MaidBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 女仆背包的客户端渲染数据缓存。
 *
 * <p>渲染数据只在客户端使用，因此由各加载器的客户端侧提供映射关系。
 */
public final class BackpackRenderDataCache {
    private static final Map<Identifier, Supplier<MaidBackpackRenderData>> FACTORIES = new HashMap<>();

    private BackpackRenderDataCache() {
    }

    /**
     * 注册背包 ID 与渲染数据的映射
     */
    public static void register(Identifier id, Supplier<MaidBackpackRenderData> factory) {
        FACTORIES.put(id, factory);
    }

    /**
     * 按 ID 取渲染数据，找不到时返回 {@link MaidBackpackRenderData#EMPTY}
     */
    public static final Function<Identifier, MaidBackpackRenderData> LOOKUP = Util.memoize(id -> {
        Supplier<MaidBackpackRenderData> factory = FACTORIES.get(id);
        if (factory == null) {
            return MaidBackpackRenderData.EMPTY;
        }
        return factory.get();
    });

    /**
     * 无背包时的渲染数据
     */
    public static MaidBackpackRenderData empty() {
        return MaidBackpackRenderData.EMPTY;
    }
}
