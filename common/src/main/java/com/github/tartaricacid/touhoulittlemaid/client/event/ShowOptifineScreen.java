package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.client.gui.mod.OptifineScreen;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MiscConfig;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import net.minecraft.client.gui.screens.Screen;

/**
 * Optifine 兼容提示界面（加载器无关）。
 */
public final class ShowOptifineScreen {
    private static boolean optifinePresent = false;
    private static boolean firstTitleScreenShown = false;

    private ShowOptifineScreen() {
    }

    /**
     * 标题界面初始化时调用，只在首次弹窗
     */
    public static void onTitleScreen(Screen screen) {
        if (firstTitleScreenShown) {
            return;
        }
        if (!MiscConfig.CLOSE_OPTIFINE_WARNING.get() && optifinePresent) {
            ScreenUtil.setScreen(new OptifineScreen(screen));
        }
        firstTitleScreenShown = true;
    }

    /**
     * 检测是否安装了 Optifine
     */
    public static void checkOptifineIsLoaded() {
        try {
            Class.forName("net.optifine.Config");
            optifinePresent = true;
        } catch (ClassNotFoundException e) {
            optifinePresent = false;
        }
    }
}
