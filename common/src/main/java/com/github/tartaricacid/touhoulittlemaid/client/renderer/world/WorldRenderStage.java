package com.github.tartaricacid.touhoulittlemaid.client.renderer.world;

/**
 * 世界渲染阶段。各加载器把自身的渲染事件映射到这些阶段。
 */
public enum WorldRenderStage {
    /**
     * 不透明几何体之后（区块方块渲染完毕）
     */
    AFTER_OPAQUE_BLOCKS,
    /**
     * 不透明几何体与实体之后
     */
    AFTER_OPAQUE_FEATURES,
    /**
     * 半透明粒子之后
     */
    AFTER_TRANSLUCENT_PARTICLES
}
