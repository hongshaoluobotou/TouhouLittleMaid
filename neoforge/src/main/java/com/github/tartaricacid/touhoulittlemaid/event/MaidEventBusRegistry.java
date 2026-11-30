package com.github.tartaricacid.touhoulittlemaid.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 中立事件在 NeoForge 事件总线上的监听注册表。
 *
 * <p>公共代码通过 {@code Platform.registerEvent} 注册监听，这里把它包装成桥接事件的订阅者，
 * 从而保证公共侧的监听与第三方通过事件总线订阅的行为一致。
 * 监听器按注册顺序执行，事件被取消后不再执行后续监听器。
 */
public final class MaidEventBusRegistry {
    private static final Map<Class<?>, List<Consumer<?>>> LISTENERS = new ConcurrentHashMap<>();

    private MaidEventBusRegistry() {
    }

    /**
     * 注册监听器
     */
    public static <T> void register(Class<T> eventClass, Consumer<T> listener) {
        boolean first = !LISTENERS.containsKey(eventClass);
        LISTENERS.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>()).add(listener);
        if (first) {
            NeoForge.EVENT_BUS.addListener(MaidEventBridge.class,
                    event -> dispatch(eventClass, event.getDelegate()));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void dispatch(Class<T> eventClass, MaidEvent event) {
        if (!eventClass.isInstance(event)) {
            return;
        }
        List<Consumer<?>> listeners = LISTENERS.get(eventClass);
        if (listeners == null) {
            return;
        }
        for (Consumer<?> raw : listeners) {
            ((Consumer<T>) raw).accept((T) event);
            if (event.isCanceled()) {
                return;
            }
        }
    }
}
