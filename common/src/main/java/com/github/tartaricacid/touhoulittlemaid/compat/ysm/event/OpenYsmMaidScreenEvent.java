package com.github.tartaricacid.touhoulittlemaid.compat.ysm.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

/**
 * 请求打开 YSM 女仆模型编辑界面的事件。客户端监听后自行打开对应 GUI。
 */
public class OpenYsmMaidScreenEvent extends MaidEvent {
    private final EntityMaid maid;

    public OpenYsmMaidScreenEvent(EntityMaid maid) {
        this.maid = maid;
    }

    public EntityMaid getMaid() {
        return maid;
    }
}
