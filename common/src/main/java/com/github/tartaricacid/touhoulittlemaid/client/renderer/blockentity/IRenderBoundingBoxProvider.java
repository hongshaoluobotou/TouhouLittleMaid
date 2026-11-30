package com.github.tartaricacid.touhoulittlemaid.client.renderer.blockentity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * 方块实体渲染器的渲染范围扩展。
 *
 * <p>NeoForge 通过 {@code IBlockEntityRendererExtension} 提供同名默认方法；
 * Fabric 端由 {@code BlockEntityRendererMixin} 把该默认方法接到原版渲染器上。
 */
public interface IRenderBoundingBoxProvider<T extends BlockEntity> {
    /**
     * 返回渲染范围的包围盒，默认是整个方块
     */
    default AABB getRenderBoundingBox(T blockEntity) {
        var pos = blockEntity.getBlockPos();
        return new AABB(pos);
    }
}
