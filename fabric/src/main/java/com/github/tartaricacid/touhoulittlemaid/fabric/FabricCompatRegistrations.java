package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.api.compat.IShearableCompat;
import com.github.tartaricacid.touhoulittlemaid.api.compat.ShearableCompatRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Fabric 端的兼容/钩子注册。
 *
 * <p>Fabric 没有 NeoForge 的 {@code IShearable}，这里注册一个基于原版剪毛逻辑的实现。
 */
public final class FabricCompatRegistrations {
    private FabricCompatRegistrations() {
    }

    /**
     * 注册平台钩子
     */
    public static void register() {
        // 软依赖模组的作物处理器需要在 SpecialCropManager 初始化之前挂载
        com.github.tartaricacid.touhoulittlemaid.entity.task.crop.SpecialCropManager.addExtraHandlerRegistrar(
                com.github.tartaricacid.touhoulittlemaid.fabric.compat.kaleidoscope.KaleidoscopeCompat::addCropHandlers);

        ShearableCompatRegistry.set(new IShearableCompat() {
            @Override
            public boolean isShearable(net.minecraft.world.entity.Entity entity) {
                return false;
            }

            @Override
            public List<ItemStack> onSheared(LivingEntity entity, ItemStack stack, Level level, @Nullable BlockPos pos) {
                return List.of();
            }
        });
    }
}
