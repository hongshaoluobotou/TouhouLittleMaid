package com.github.tartaricacid.touhoulittlemaid.neoforge.compat;

import com.github.tartaricacid.touhoulittlemaid.api.compat.IShearableCompat;
import com.github.tartaricacid.touhoulittlemaid.api.compat.ShearableCompatRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.IShearable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * NeoForge 端的剪毛目标实现，基于 NeoForge 的 {@link IShearable}。
 */
public final class NeoForgeShearableCompat {
    private NeoForgeShearableCompat() {
    }

    /**
     * 注册剪毛目标实现
     */
    public static void register() {
        ShearableCompatRegistry.set(new IShearableCompat() {
            @Override
            public boolean isShearable(Entity entity) {
                return entity instanceof IShearable shearable
                        && shearable.isShearable(null, ItemStack.EMPTY, entity.level(), entity.blockPosition());
            }

            @Override
            public List<ItemStack> onSheared(LivingEntity entity, ItemStack stack, Level level, @Nullable BlockPos pos) {
                if (entity instanceof IShearable shearable) {
                    return shearable.onSheared(null, stack, level, pos);
                }
                return List.of();
            }
        });
    }
}
