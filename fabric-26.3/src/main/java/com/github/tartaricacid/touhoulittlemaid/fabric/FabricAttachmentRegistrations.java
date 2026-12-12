package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.platform.fabric.FabricAttachmentHelper;

/**
 * Fabric 端的实体附加数据注册。
 *
 * <p>附加数据类型必须在创建时立即注册，因此这里只做类加载，触发 {@link GeckoMaidEntity} 的静态初始化。
 */
public final class FabricAttachmentRegistrations {
    private FabricAttachmentRegistrations() {
    }

    /**
     * 确保客户端渲染缓存用的附加数据已注册
     */
    public static void register() {
        FabricAttachmentHelper.register("gecko_maid", GeckoMaidEntity.TYPE);
    }
}
