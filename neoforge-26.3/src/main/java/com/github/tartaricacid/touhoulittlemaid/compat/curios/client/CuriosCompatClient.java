package com.github.tartaricacid.touhoulittlemaid.compat.curios.client;

import com.github.tartaricacid.touhoulittlemaid.compat.curios.CuriosCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.curios.menu.CuriosContainer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.TabIndex;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenMaidGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import net.minecraft.client.gui.components.AbstractWidget;
//#if MC<260400
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
//#endif

import java.util.function.BiFunction;

/**
 * Curios 兼容的客户端部分。
 *
 * <p>必须与 {@link CuriosCompat} 分开：专用服务器会加载 {@code CuriosCompat}（{@code CompatRegistry}
 * 在 {@code InterModEnqueueEvent} 里调 {@code CuriosCompat::init}），而本类引用了
 * {@code AbstractWidget}/{@code Screen} 等仅客户端存在的类。放在同一个类里会让服务器在类校验阶段
 * 抛 {@code NoClassDefFoundError: net/minecraft/client/gui/components/AbstractWidget}。
 */
public final class CuriosCompatClient {
    private CuriosCompatClient() {
    }

    /**
     * 获取饰品界面按钮的创建函数（仅客户端调用）
     */
    public static BiFunction<Integer, Integer, AbstractWidget> createCuriosButton(EntityMaid maid) {
        return (leftPos, topPos) -> new CuriosButton(leftPos, topPos, false, btn ->
                NetworkHandler.sendToServer(new OpenMaidGuiPackage(maid.getId(), TabIndex.CURIOS)));
    }

//#if MC<260400
    public static void registerScreen(RegisterMenuScreensEvent event) {
        event.register(CuriosContainer.TYPE, CuriosContainerScreen::new);
    }
//#else
    public static void registerScreen() {
        ClientRegistrations.screen(CuriosContainer.TYPE, CuriosContainerScreen::new);
    }
//#endif

    public static void clientUpdatePage(int page) {
        if (CuriosCompat.isLoadedOrEnable() && ScreenUtil.getScreen() instanceof CuriosContainerScreen screen) {
            screen.updatePage(page);
        }
    }

    public static void clientResetPage() {
        if (CuriosCompat.isLoadedOrEnable() && ScreenUtil.getScreen() instanceof CuriosContainerScreen screen) {
            screen.updatePage(screen.getPage());
        }
    }
}
