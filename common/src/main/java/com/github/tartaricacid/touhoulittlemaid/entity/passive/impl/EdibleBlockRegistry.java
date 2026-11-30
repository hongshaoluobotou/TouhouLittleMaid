package com.github.tartaricacid.touhoulittlemaid.entity.passive.impl;

import com.github.tartaricacid.touhoulittlemaid.api.block.IMaidEdibleBlock;

/**
 * 可食用方块注册视图。
 *
 * <p>兼容层只需要这个最小接口即可向女仆的“偷吃方块”行为添加条目。
 */
@FunctionalInterface
public interface EdibleBlockRegistry {
    /**
     * 添加一个可食用方块
     */
    void add(IMaidEdibleBlock edibleBlock);
}
