package com.github.tartaricacid.touhoulittlemaid.api.compat;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.MenuProvider;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * {@link IMaidExtraGuiProvider} 的注册表。
 *
 * <p>用于把 Curios 等软依赖的界面从公共代码中解耦。
 */
public final class MaidExtraGuiRegistry {
    private static final List<IMaidExtraGuiProvider> PROVIDERS = new CopyOnWriteArrayList<>();

    private MaidExtraGuiRegistry() {
    }

    /**
     * 注册提供者
     */
    public static void register(IMaidExtraGuiProvider provider) {
        PROVIDERS.add(provider);
    }

    /**
     * 查找第一个可用的提供者
     *
     * @return 没有可用提供者时返回 {@code null}
     */
    public static MenuProvider find(EntityMaid maid) {
        for (IMaidExtraGuiProvider provider : PROVIDERS) {
            MenuProvider provider1 = provider.create(maid);
            if (provider1 != null) {
                return provider1;
            }
        }
        return null;
    }
}
