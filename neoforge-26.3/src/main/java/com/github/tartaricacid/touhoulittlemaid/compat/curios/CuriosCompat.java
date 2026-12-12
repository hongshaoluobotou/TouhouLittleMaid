package com.github.tartaricacid.touhoulittlemaid.compat.curios;

import com.github.tartaricacid.touhoulittlemaid.api.compat.MaidExtraGuiRegistry;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidTombstoneEvent;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.menu.CuriosContainer;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.world.MenuProvider;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Curios 兼容的服务端/公共部分。
 *
 * <p>这里只允许出现两端都存在的类：专用服务器会加载本类，任何
 * {@code net.minecraft.client.*} 引用都会在类校验阶段抛 {@code NoClassDefFoundError}。
 * 界面按钮、菜单界面注册等客户端内容见 {@code compat.curios.client.CuriosCompatClient}。
 */
public class CuriosCompat {
    private static boolean IS_LOADED = false;

    public static void init() {
        IS_LOADED = true;
        NeoForge.EVENT_BUS.register(new CuriosEvent());
        // 女仆墓碑生成时转移 Curios 饰品（公共事件，通过 Platform 派发）
        Platform.get().registerEvent(MaidTombstoneEvent.class, CuriosEvent::onMaidTombstone);
        // 把 Curios 界面接入女仆主界面的“饰品页”
        MaidExtraGuiRegistry.register(CuriosCompat::create);
    }

    public static boolean isLoaded() {
        return IS_LOADED;
    }

    public static boolean isLoadedOrEnable() {
        return isLoaded() && MaidConfig.ENABLE_MAID_CURIOS.get();
    }

    public static MenuProvider create(EntityMaid maid) {
        if (isLoadedOrEnable()) {
            return CuriosContainer.create(maid);
        } else {
            return maid.getMaidBackpackType().getGuiProvider(maid.getId());
        }
    }
}
