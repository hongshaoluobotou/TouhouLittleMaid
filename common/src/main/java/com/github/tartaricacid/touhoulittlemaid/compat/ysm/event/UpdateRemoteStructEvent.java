package com.github.tartaricacid.touhoulittlemaid.compat.ysm.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;

/**
 * YSM 远端结构体（漫游变量）更新事件。客户端监听后把变量同步给 YSM 模型。
 */
public class UpdateRemoteStructEvent extends MaidEvent {
    private final EntityMaid maid;
    private final Object2FloatOpenHashMap<String> roamingVars;

    public UpdateRemoteStructEvent(EntityMaid maid, Object2FloatOpenHashMap<String> roamingVars) {
        this.maid = maid;
        this.roamingVars = roamingVars;
    }

    public EntityMaid getMaid() {
        return maid;
    }

    public Object2FloatOpenHashMap<String> getRoamingVars() {
        return roamingVars;
    }
}
