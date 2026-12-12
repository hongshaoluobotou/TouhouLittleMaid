package com.github.tartaricacid.touhoulittlemaid.fabric.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.AbstractMaidProvider;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.fabric.api.event.AddJadeInfoEvent;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

// Fabric 端女仆组件 provider：复用 common 的纯拼装逻辑，仅覆写扩展点投递为 Fabric 等价事件。
// 必须留在 fabric 模块，因为引用的 AddJadeInfoEvent 是 Fabric 专属事件类（不引入 NeoForge 依赖）。
// 用普通单例类而非枚举：枚举无法再继承抽象基类 AbstractMaidProvider。
public final class MaidProvider extends AbstractMaidProvider {
    public static final MaidProvider INSTANCE = new MaidProvider();

    private MaidProvider() {
    }

    @Override
    protected void postAddInfoEvent(EntityMaid maid, ITooltip iTooltip, IPluginConfig iPluginConfig) {
        // 与 NeoForge 端 postEvent(new AddJadeInfoEvent(...)) 语义一致：
        // 经平台事件派发器派发给第三方附属 mod 追加信息，并保留取消语义。
        Platform.get().postEvent(new AddJadeInfoEvent(maid, iTooltip, iPluginConfig));
    }
}
