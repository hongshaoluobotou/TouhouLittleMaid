package com.github.tartaricacid.touhoulittlemaid.geckolib3.core.molang.builtin.math;

import com.github.tartaricacid.touhoulittlemaid.molang.runtime.ExecutionContext;
import com.github.tartaricacid.touhoulittlemaid.molang.runtime.Function;

public class Clamp implements Function {
    @Override
    public Object evaluate(ExecutionContext<?> context, ArgumentCollection arguments) {
        float value = arguments.getAsFloat(context, 0);
        float min = arguments.getAsFloat(context, 1);
        float max = arguments.getAsFloat(context, 2);
        // 保留旧版 Mth.clamp 对动态上下界倒置和 NaN 的处理。
        return value < min ? min : Math.min(value, max);
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 3;
    }
}
