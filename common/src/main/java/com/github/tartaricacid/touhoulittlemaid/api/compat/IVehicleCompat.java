package com.github.tartaricacid.touhoulittlemaid.api.compat;

import org.jetbrains.annotations.Nullable;

/**
 * 软依赖模组的载具判断钩子。
 *
 * <p>部分枪械类模组的载具并不是原版意义的“骑乘载具”，公共代码在判断骑乘关系时需要额外询问。
 * 各加载器的兼容层可以注册实现，未注册时恒为 {@code false}。
 */
public interface IVehicleCompat {
    /**
     * @return 未注册时的空实现
     */
    static IVehicleCompat empty() {
        return entity -> false;
    }

    /**
     * 判断实体是否为兼容模组的载具
     *
     * @param entity 被检查的实体
     * @return 是兼容载具时返回 {@code true}
     */
    boolean isVehicle(@Nullable Object entity);
}
