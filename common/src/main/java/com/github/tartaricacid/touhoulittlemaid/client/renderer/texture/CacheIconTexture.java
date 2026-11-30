package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * 模型图标缓存纹理。
 *
 * <p>上游继承 {@code AbstractTexture} 并在 {@code load(ResourceManager)} 里用
 * {@code TextureUtil.prepareImage} 上传；26.3 已移除 {@code AbstractTexture#load} 与
 * {@code TextureUtil.prepareImage}，改由 {@link DynamicTexture} 在创建时即分配并上传，
 * 因此这里直接包装它。
 */
public final class CacheIconTexture extends DynamicTexture {
    private final Identifier modelId;

    public CacheIconTexture(Identifier modelId, NativeImage image) {
        super(() -> "Cache icon: " + modelId, image);
        this.modelId = modelId;
    }

    public Identifier getModelId() {
        return modelId;
    }
}
