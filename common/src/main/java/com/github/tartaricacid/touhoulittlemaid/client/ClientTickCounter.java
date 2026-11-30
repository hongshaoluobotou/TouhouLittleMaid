package com.github.tartaricacid.touhoulittlemaid.client;

import net.minecraft.client.Minecraft;

/**
 * 客户端 tick 计数与刷新率缓存（加载器无关）。
 *
 * <p>各加载器的客户端入口在每个客户端 tick 调用 {@link #tick()}。
 */
public final class ClientTickCounter {
    private static int tickCount;
    private static int refreshRate = 60;

    private ClientTickCounter() {
    }

    /**
     * 客户端 tick 时调用
     */
    public static void tick() {
        tickCount++;
        var videoMode = Minecraft.getInstance().getWindow().getActiveVideoMode();
        if (videoMode != null) {
            refreshRate = (int) videoMode.getRefreshRate();
        }
    }

    /**
     * @return 客户端已运行的 tick 数
     */
    public static int getTickCount() {
        return tickCount;
    }

    /**
     * @return 显示器刷新率，读取失败时回退到 60
     */
    public static int getRefreshRate() {
        return refreshRate;
    }
}
