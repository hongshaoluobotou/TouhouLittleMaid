package com.github.tartaricacid.touhoulittlemaid.api.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 剪毛目标判断钩子。
 *
 * <p>26.3 的剪毛目标由加载器接口描述（如 NeoForge 的 {@code IShearable}），
 * 公共代码只通过本接口访问，未注册实现时没有可剪毛的目标。
 */
public interface IShearableCompat {
    /**
     * @return 未注册时的空实现
     */
    static IShearableCompat empty() {
        return new IShearableCompat() {
            @Override
            public boolean isShearable(Entity entity) {
                return false;
            }

            @Override
            public List<ItemStack> onSheared(LivingEntity entity, ItemStack stack, Level level, BlockPos pos) {
                return List.of();
            }
        };
    }

    /**
     * 判断实体是否可以被剪毛
     */
    boolean isShearable(Entity entity);

    /**
     * 执行剪毛并返回掉落物
     */
    List<ItemStack> onSheared(LivingEntity entity, ItemStack stack, Level level, @Nullable BlockPos pos);
}
