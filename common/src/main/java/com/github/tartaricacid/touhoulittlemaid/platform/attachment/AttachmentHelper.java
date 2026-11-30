package com.github.tartaricacid.touhoulittlemaid.platform.attachment;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

/**
 * 附加数据相关的常量与便捷访问。
 */
public final class AttachmentHelper {
    /**
     * NeoForge 端附加数据在 NBT 中的键名
     */
    public static final String ATTACHMENTS_NBT_KEY = "neoforge:attachments";

    private AttachmentHelper() {
    }

    /**
     * @return 当前加载器附加数据在 NBT 中的根键名（NeoForge 为 neoforge:attachments，Fabric 为 fabric:attachments）
     */
    public static String nbtKey() {
        return Platform.get().getAttachmentHelper().attachmentsNbtKey();
    }
}
