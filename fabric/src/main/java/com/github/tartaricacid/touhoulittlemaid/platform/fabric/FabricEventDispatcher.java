package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Fabric 端的自定义事件派发器。
 *
 * <p>Fabric 没有通用事件总线，这里维护一个按事件类型分组的监听器表。
 * 监听器按注册顺序执行，事件被取消后不再执行后续监听器（与 NeoForge 的
 * {@code receiveCanceled = false} 语义保持一致）。
 */
public final class FabricEventDispatcher {
    private static final Map<Class<?>, List<Consumer<?>>> LISTENERS = new ConcurrentHashMap<>();

    private FabricEventDispatcher() {
    }

    /**
     * 注册监听器
     */
    public static <T> void register(Class<T> eventType, Consumer<T> listener) {
        LISTENERS.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    /**
     * 派发事件并返回事件本身
     */
    @SuppressWarnings("unchecked")
    public static <T> T post(T event) {
        List<Consumer<?>> listeners = LISTENERS.get(event.getClass());
        if (listeners != null) {
            for (Consumer<?> raw : listeners) {
                ((Consumer<T>) raw).accept(event);
                if (event instanceof MaidEvent maidEvent && maidEvent.isCanceled()) {
                    break;
                }
            }
        }
        return event;
    }
}
