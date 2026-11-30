package com.github.tartaricacid.touhoulittlemaid.entity.ai.fishing;

import com.github.tartaricacid.touhoulittlemaid.api.entity.fishing.IFishingType;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class FishingTypeManager {
    /**
     * 加载器侧追加的钓鱼类型注册器
     */
    private static final List<java.util.function.Consumer<FishingTypeManager>> EXTRA_TYPE_REGISTRARS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * 注册一个额外的钓鱼类型注册器
     */
    public static void addExtraTypeRegistrar(java.util.function.Consumer<FishingTypeManager> registrar) {
        EXTRA_TYPE_REGISTRARS.add(registrar);
    }

    private static final List<IFishingType> FISHING_TYPES = Lists.newArrayList();
    private static final DefaultFishingType DEFAULT_FISHING_TYPE = new DefaultFishingType();

    public void addFishingType(IFishingType fishingType) {
        FISHING_TYPES.add(fishingType);
    }

    public static void init() {
        FishingTypeManager manager = new FishingTypeManager();
        // 软依赖模组的鱼竿由加载器通过 addExtraTypeRegistrar 追加
        for (java.util.function.Consumer<FishingTypeManager> registrar : EXTRA_TYPE_REGISTRARS) {
            registrar.accept(manager);
        }
    }

    public static IFishingType getFishingType(ItemStack itemStack) {
        for (IFishingType fishingType : FISHING_TYPES) {
            if (fishingType.isFishingRod(itemStack)) {
                return fishingType;
            }
        }
        return DEFAULT_FISHING_TYPE;
    }
}