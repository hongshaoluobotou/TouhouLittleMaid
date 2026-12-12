package com.github.tartaricacid.touhoulittlemaid.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * NeoForge 事件桥。
 *
 * <p>模组自定义事件（继承自加载器无关的 {@link MaidEvent}）在 NeoForge 端派发时，
 * 会被包装成本类投递到 {@code NeoForge.EVENT_BUS}，使第三方模组可以通过常规的
 * {@code @SubscribeEvent} 订阅。
 */
public class MaidEventBridge extends Event implements ICancellableEvent {
    private final MaidEvent delegate;

    public MaidEventBridge(MaidEvent delegate) {
        this.delegate = delegate;
        if (delegate.isCanceled()) {
            // ICancellableEvent 的取消状态与委托事件双向同步
            this.setCanceled(true);
        }
    }

    /**
     * @return 原始的中立事件
     */
    public @NotNull MaidEvent getDelegate() {
        return this.delegate;
    }

    /**
     * 按事件的具体类型取强类型委托
     */
    public <T extends MaidEvent> T getDelegate(Class<T> type) {
        return type.cast(this.delegate);
    }

    /**
     * 同步取消状态回到中立事件
     */
    public void syncBack() {
        if (this.isCanceled()) {
            this.delegate.setCanceled(true);
        }
    }

    /**
     * 用于判断是否为桥接事件
     */
    @Nullable
    public static MaidEvent unwrap(Object event) {
        return event instanceof MaidEventBridge bridge ? bridge.getDelegate() : null;
    }
}
