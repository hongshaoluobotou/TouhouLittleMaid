package com.github.tartaricacid.touhoulittlemaid.api.client;

/**
 * {@link IClientHooks} 的注册表。
 *
 * <p>客户端启动时调用 {@link #set(IClientHooks)} 注册实现，服务端保持空实现。
 */
public final class ClientHooksRegistry {
    private static volatile IClientHooks hooks = IClientHooks.empty();

    private ClientHooksRegistry() {
    }

    /**
     * 注册客户端钩子实现
     */
    public static void set(IClientHooks clientHooks) {
        hooks = clientHooks;
    }

    /**
     * @return 当前客户端钩子
     */
    public static IClientHooks get() {
        return hooks;
    }
}
