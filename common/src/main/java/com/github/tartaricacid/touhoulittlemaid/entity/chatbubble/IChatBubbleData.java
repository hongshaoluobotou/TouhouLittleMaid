package com.github.tartaricacid.touhoulittlemaid.entity.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.Map;

public interface IChatBubbleData {
    /**
     * 默认提供的两种气泡背景，推荐 type2
     */
    Identifier TYPE_1 = IdentifierUtil.modLoc("textures/entity/chat_bubble/type1.png");
    Identifier TYPE_2 = IdentifierUtil.modLoc("textures/entity/chat_bubble/type2.png");

    /**
     * 默认的气泡持续时间，15 秒
     */
    int DEFAULT_EXIST_TICK = 15 * 20;

    /**
     * 默认的气泡优先级
     */
    int DEFAULT_PRIORITY = 0;

    /**
     * 气泡的持续时间
     *
     * @return 单位：tick
     */
    int existTick();

    /**
     * 气泡对应的序列化器的注册 ID
     *
     * @return 气泡对应的序列化器的注册 ID
     */
    Identifier id();

    /**
     * 气泡的优先级，数字越大越高
     *
     * @return 气泡的优先级
     */
    default int priority() {
        return DEFAULT_PRIORITY;
    }

    /**
     * 客户端的渲染类
     *
     * <p>渲染器依赖客户端绘制 API，由加载器的客户端实现创建；服务端调用返回 {@code null}。
     * 渲染器按位置缓存，避免每帧重建。
     *
     * @param position 排列位置
     * @return 渲染类
     */
    default IChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position position) {
        Map<IChatBubbleRenderer.Position, IChatBubbleRenderer> cache;
        synchronized (RenderCache.CACHE) {
            cache = RenderCache.CACHE.computeIfAbsent(this,
                    k -> new java.util.EnumMap<>(IChatBubbleRenderer.Position.class));
        }
        synchronized (cache) {
            return cache.computeIfAbsent(position, p -> {
                Object renderer = com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get()
                        .createChatBubbleRenderer(this, p);
                return renderer instanceof IChatBubbleRenderer typed ? typed : null;
            });
        }
    }

    /**
     * 渲染器缓存：气泡数据实例 → 排列位置 → 渲染器。
     *
     * <p>用弱引用键，避免气泡数据被移除后渲染器无法回收。
     */
    final class RenderCache {
        private static final Map<IChatBubbleData, Map<IChatBubbleRenderer.Position, IChatBubbleRenderer>> CACHE =
                java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

        private RenderCache() {
        }
    }

    /**
     * 数据的序列化器，用于服务端向客户端同步数据
     */
    interface ChatSerializer {
        /**
         * 读取数据
         *
         * @param buf 数据包
         * @return 数据
         * @apiNote 往客户端同步的数据里，不需要同步 existTick 和 priority，这两个数据仅在服务端有效
         */
        IChatBubbleData readFromBuff(FriendlyByteBuf buf);

        /**
         * 写入数据
         *
         * @param buf  数据包
         * @param data 数据
         */
        void writeToBuff(FriendlyByteBuf buf, IChatBubbleData data);
    }
}
