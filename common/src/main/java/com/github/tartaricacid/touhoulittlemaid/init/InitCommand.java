package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.command.arguments.HandleTypeArgument;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;

/**
 * 命令参数类型注册。
 */
public final class InitCommand {
    private InitCommand() {
    }

    /**
     * 由 {@link CommonInit#bootstrap()} 调用
     */
    public static void bootstrap() {
        Platform.get().getRegistries().registerCommandArgumentType(InitHelper.id("handle_types"),
                HandleTypeArgument.class, SingletonArgumentInfo.contextFree(HandleTypeArgument::type));
    }
}
