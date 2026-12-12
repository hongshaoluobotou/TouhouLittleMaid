package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public final class CacheIconTexture extends TextureProvider2d {
    private final Identifier modelId;
    private final int width;
    private final int height;
    private final int[] pixels;

    public CacheIconTexture(Identifier modelId, NativeImage image) {
        this.modelId = modelId;
        try (image) {
            width = image.getWidth();
            height = image.getHeight();
            pixels = image.getPixelsABGR();
        }
    }

    public Identifier getModelId() {
        return modelId;
    }

    @Override
    public TextureContents prepareState(ResourceManager manager, Identifier identifier) {
        // 资源重载时旧 GPU 纹理会先释放，每次都从缓存像素重新创建。
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelABGR(x, y, pixels[y * width + x]);
            }
        }
        return new TextureContents(image, null);
    }
}
