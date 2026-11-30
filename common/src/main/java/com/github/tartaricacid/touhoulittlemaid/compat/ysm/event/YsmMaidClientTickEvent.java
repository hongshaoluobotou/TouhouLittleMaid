package com.github.tartaricacid.touhoulittlemaid.compat.ysm.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

/**
 * 客户端每刻触发，用于驱动 YSM 模型的状态同步（如动画、变量推送）。
 */
public class YsmMaidClientTickEvent extends MaidEvent {
    private final EntityMaid maid;

    public YsmMaidClientTickEvent(EntityMaid maid) {
        this.maid = maid;
    }

    public EntityMaid getMaid() {
        return maid;
    }
}
