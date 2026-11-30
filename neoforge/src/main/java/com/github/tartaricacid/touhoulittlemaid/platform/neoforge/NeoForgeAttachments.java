package com.github.tartaricacid.touhoulittlemaid.platform.neoforge;

import com.github.tartaricacid.touhoulittlemaid.ModInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentType;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * NeoForge 端的附加数据注册辅助。
 *
 * <p>附加数据必须在模组总线上注册，因此这里收集所有类型，由入口点统一提交。
 */
public final class NeoForgeAttachments {
    private static final DeferredRegister<AttachmentType<?>> REGISTER =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModInfo.MOD_ID);
    private static final Map<String, IAttachmentType<?>> TYPES = new LinkedHashMap<>();

    private NeoForgeAttachments() {
    }

    /**
     * 注册一个附加数据类型
     */
    public static <T> IAttachmentType<T> register(String name, IAttachmentType<T> type) {
        if (TYPES.putIfAbsent(name, type) != null) {
            // 已经登记过（例如客户端入口点重复调用），直接返回，避免重复注册
            return type;
        }
        if (type instanceof NeoForgeAttachmentHelper.NeoAttachmentType<T> neoType) {
            REGISTER.register(name, neoType::delegate);
            return type;
        }
        throw new IllegalArgumentException("不是 NeoForge 端的附加数据类型: " + type);
    }

    /**
     * 提交到模组总线
     */
    public static void registerAll(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
    }

    /**
     * @return 已注册的附加数据类型
     */
    public static Map<String, IAttachmentType<?>> getTypes() {
        return TYPES;
    }
}
