package com.github.tartaricacid.touhoulittlemaid.geckolib3.core;

/**
 * 渲染状态中的插值时间访问接口。
 *
 * <p>NeoForge 会给原版渲染状态补上 {@code partialTick} 字段，原版没有；
 * 公共 mixin 把 {@code EntityRenderState} 实现为本接口并在抽取渲染状态时写入数值，
 * 这样 Gecko 动画在两个加载器上都能拿到准确的插值时间。
 */
public interface GeckoRenderStatePartialTick {
    /**
     * @return 渲染状态对应的部分 tick
     */
    float tlm$getPartialTick();

    /**
     * 写入部分 tick
     */
    void tlm$setPartialTick(float partialTick);
}
