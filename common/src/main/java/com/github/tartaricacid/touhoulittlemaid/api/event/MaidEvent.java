package com.github.tartaricacid.touhoulittlemaid.api.event;

/**
 * 模组自定义事件的基类（加载器无关）。
 *
 * <p>NeoForge 端在派发时会把它包装成可取消事件，Fabric 端直接调用监听器；
 * 事件本身通过 {@link #setCanceled(boolean)} 记录取消状态。
 */
public abstract class MaidEvent {
    private boolean canceled = false;

    /**
     * @return 事件是否已被取消
     */
    public boolean isCanceled() {
        return this.canceled;
    }

    /**
     * 取消本事件
     */
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
