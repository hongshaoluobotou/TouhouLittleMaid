package com.github.tartaricacid.touhoulittlemaid.client.input;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/**
 * 模组按键与按键分类（加载器无关）。
 *
 * <p>按键的实际注册与事件监听由各加载器完成，这里只保存映射实例与默认绑定。
 */
public final class MaidKeyMappings {
    /**
     * 女仆按键分类
     */
    public static final KeyMapping.Category MAID_CATEGORY = new KeyMapping.Category(IdentifierUtil.modLoc("main"));

    /**
     * 语音输入（STT）按键，按住说话
     */
    public static final KeyMapping STT_CHAT_KEY = new KeyMapping(
            "key.touhou_little_maid.stt_chat.desc",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_X,
            MAID_CATEGORY
    );

    /**
     * 下扫帚按键
     */
    public static final KeyMapping DISMOUNT_KEY = new KeyMapping(
            "key.touhou_little_maid.dismount.desc",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_C,
            MAID_CATEGORY
    );

    private MaidKeyMappings() {
    }
}
