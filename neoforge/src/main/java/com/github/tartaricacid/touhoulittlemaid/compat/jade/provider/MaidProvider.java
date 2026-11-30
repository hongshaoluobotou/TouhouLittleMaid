package com.github.tartaricacid.touhoulittlemaid.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.api.event.AddJadeInfoEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

// NeoForge 端女仆组件 provider：复用 common 的 AbstractMaidProvider 纯拼装逻辑，
// 仅覆写扩展点投递为 NeoForge 专属事件 AddJadeInfoEvent（继承 NeoForge Event，走 EVENT_BUS）。
// 用普通单例类而非枚举：需继承抽象基类 AbstractMaidProvider。
public final class MaidProvider extends AbstractMaidProvider {
    public static final MaidProvider INSTANCE = new MaidProvider();

    private MaidProvider() {
    }

    @Override
    protected void postAddInfoEvent(EntityMaid maid, ITooltip iTooltip, IPluginConfig iPluginConfig) {
        Platform.get().postEvent(new AddJadeInfoEvent(maid, iTooltip, iPluginConfig));
    }
}
