package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

//#if MC<260400
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.resources.Identifier;

public abstract class SizeTexture extends ReloadableTexture {
    public SizeTexture(Identifier resourceId) {
        super(resourceId);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    /** 检查模型包内的纹理文件是否存在。 */
    public boolean exists() {
        return isExist();
    }

    /** @deprecated 保留旧扩展的实现入口，调用方请使用 {@link #exists()}。 */
    @Deprecated
    public abstract boolean isExist();
}
//#else
import net.minecraft.client.renderer.texture.TextureHandle;

public interface SizeTexture extends TextureHandle {
    boolean isMissing();

    int getWidth();

    int getHeight();
}
//#endif
