package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import javax.annotation.Nullable;

/** 女仆处理的 TaCZ 射击结果，按外部枚举的名称匹配。UNKNOWN 是本地回退值。 */
enum TaczShootResult {
    SUCCESS, NOT_DRAW, NEED_BOLT, NO_AMMO, COOL_DOWN, IS_DRAWING, IS_BOLTING,
    IS_RELOADING, IS_SPRINTING, IS_MELEE, OVERHEATED, ID_NOT_EXIST, NOT_GUN, UNKNOWN;

    @Nullable
    static TaczShootResult from(@Nullable Object result) {
        if (!(result instanceof Enum<?> value)) {
            return null;
        }
        try {
            return valueOf(value.name());
        } catch (IllegalArgumentException ignored) {
            return UNKNOWN;
        }
    }
}
