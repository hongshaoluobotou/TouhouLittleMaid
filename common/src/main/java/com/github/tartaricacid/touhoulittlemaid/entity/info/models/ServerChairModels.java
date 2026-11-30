package com.github.tartaricacid.touhoulittlemaid.entity.info.models;

import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.ChairModelInfo;
import org.jspecify.annotations.Nullable;

/**
 * 服务端已加载的椅子模型表。
 *
 * <p>对应上游 {@code entity/info/models/ServerChairModels}，由 {@code ServerChairModelPackLoader}
 * 读取各模型包里的 {@code maid_chair.json} 填充。
 */
public final class ServerChairModels extends AbstractServerModels<ChairModelInfo> {
    private static @Nullable ServerChairModels INSTANCE;

    public ServerChairModels() {
        super("maid_chair.json");
    }

    public static ServerChairModels getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ServerChairModels();
        }
        return INSTANCE;
    }

    public int getModelSize() {
        return idInfoMap.size();
    }
}
