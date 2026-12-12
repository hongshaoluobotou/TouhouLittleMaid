package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

import com.github.tartaricacid.touhoulittlemaid.client.resource.accessor.ResourceAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public final class CustomPackTexture implements TextureProvider<CustomPackTexture.TextureState, SizeTexture> {
    private final ResourceAccessor accessor;
    private final Identifier texturePath;

    public CustomPackTexture(ResourceAccessor accessor, Identifier texturePath) {
        this.accessor = accessor;
        this.texturePath = texturePath;
    }

    public boolean exists() {
        return this.accessor.exists("assets/%s/%s".formatted(texturePath.getNamespace(), texturePath.getPath()));
    }

    @Override
    public TextureState prepareState(ResourceManager resourceManager, Identifier identifier) throws IOException {
        String path = "assets/%s/%s".formatted(identifier.getNamespace(), identifier.getPath());
        try (InputStream stream = accessor.open(path)) {
            return new TextureState(NativeImage.read(stream), false);
        }
    }

    @Override
    public TextureState missingState() {
        return new TextureState(TextureContents.createMissing().image(), true);
    }

    @Override
    public SizeTexture createTexture(TextureState state, Identifier identifier) {
        TextureResources resources = TextureResources.from2dImage(() -> "Custom pack texture: " + identifier, state.image());
        return new Handle(resources, state.image().getWidth(), state.image().getHeight(), state.isMissing());
    }

    @Override
    public void dumpContents(Identifier identifier, Path outputDirectory, SizeTexture texture) {
        if (texture instanceof Handle handle) {
            handle.resources.dumpContents(identifier, outputDirectory);
        }
    }

    @Override
    public void releaseTexture(SizeTexture texture) {
        if (texture instanceof Handle handle) {
            handle.resources.close();
        }
    }

    public record TextureState(NativeImage image, boolean isMissing) implements TextureProvider.IntermediaryResources {
        @Override
        public void close() {
            image.close();
        }
    }

    private record Handle(TextureResources resources, int getWidth, int getHeight, boolean isMissing) implements SizeTexture {
        @Override
        public com.mojang.renderpearl.api.textures.GpuTextureView textureView() {
            return resources.textureView();
        }

        @Override
        public com.mojang.renderpearl.api.textures.GpuSampler sampler() {
            return resources.sampler();
        }
    }
}
