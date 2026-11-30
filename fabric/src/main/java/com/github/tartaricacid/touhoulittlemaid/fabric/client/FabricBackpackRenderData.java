package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BackpackRenderDataCache;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.BigBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.MiddleBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.backpack.SmallBackpackRenderData;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BigBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.MiddleBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.SmallBackpack;

/**
 * Fabric 端的背包渲染数据注册（NeoForge 在客户端入口注册同样的内容）。
 */
public final class FabricBackpackRenderData {
    private FabricBackpackRenderData() {
    }

    /**
     * 注册小/中/大背包的渲染数据
     */
    public static void register() {
        BackpackRenderDataCache.register(SmallBackpack.ID, SmallBackpackRenderData::new);
        BackpackRenderDataCache.register(MiddleBackpack.ID, MiddleBackpackRenderData::new);
        BackpackRenderDataCache.register(BigBackpack.ID, BigBackpackRenderData::new);
    }
}
