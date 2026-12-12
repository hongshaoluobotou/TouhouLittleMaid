package com.github.tartaricacid.touhoulittlemaid.compat.tbackpack;

import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.BackpackProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.ContainerRef;
import com.github.tartaricacid.touhoulittlemaid.compat.extracontainer.ExtraContainerManager;
import com.github.tartaricacid.touhoulittlemaid.compat.tbackpack.curios.TBackpackSlotRef;
import net.minecraft.world.item.ItemStack;

/**
 * Travelers Backpack 兼容：把女仆饰品栏（背饰槽）里的旅行背包当作额外容器参与
 * 拾取 / 物品请求 / 装备转移。
 *
 * <p>本类由 {@code CompatRegistry#checkModLoad} 门控，仅在 Travelers Backpack 存在时初始化，
 * 因此内部的 {@link TBackpackCompatInner} 与 {@link TBackpackSlotRef} 不会在缺失时被类加载。
 */
public class TBackpackCompat {
    private static boolean IS_LOADED = false;

    public static void init() {
        IS_LOADED = true;
        ExtraContainerManager.register(new TBackpackProvider());
    }

    public static boolean isLoaded() {
        return IS_LOADED;
    }

    public static boolean isBackpack(ItemStack stack) {
        if (isLoaded()) {
            return TBackpackCompatInner.isBackpack(stack);
        }
        return false;
    }

    private static class TBackpackProvider implements BackpackProvider {
        @Override
        public boolean isBackpack(ItemStack stack) {
            return TBackpackCompatInner.isBackpack(stack);
        }

        @Override
        public ContainerRef createSlotRef(String slotType, int slotIndex) {
            return new TBackpackSlotRef(slotType, slotIndex);
        }
    }
}
