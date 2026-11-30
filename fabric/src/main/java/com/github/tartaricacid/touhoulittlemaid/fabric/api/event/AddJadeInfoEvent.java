package com.github.tartaricacid.touhoulittlemaid.fabric.api.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Fabric 端的「追加女仆信息」扩展事件，等价于 NeoForge 端的
 * {@code neoforge...api.event.AddJadeInfoEvent}（后者继承 NeoForge 的 Event 基类，走 EVENT_BUS）。
 *
 * <p>为避免 common 引入 NeoForge 依赖，这里改用模组自有的 {@link MaidEvent} 基类，
 * 由 {@code FabricEventDispatcher} 按事件类型派发给监听器，并保留取消语义
 * （事件被取消后不再执行后续监听器，与 NeoForge 端一致）。Jade 不装时本类永不被触达。
 */
public class AddJadeInfoEvent extends MaidEvent {
    private final EntityMaid maid;
    private final ITooltip tooltip;
    private final IPluginConfig pluginConfig;

    public AddJadeInfoEvent(EntityMaid maid, ITooltip tooltip, IPluginConfig pluginConfig) {
        this.maid = maid;
        this.tooltip = tooltip;
        this.pluginConfig = pluginConfig;
    }

    public EntityMaid getMaid() {
        return maid;
    }

    public ITooltip getTooltip() {
        return tooltip;
    }

    public IPluginConfig getPluginConfig() {
        return pluginConfig;
    }
}
