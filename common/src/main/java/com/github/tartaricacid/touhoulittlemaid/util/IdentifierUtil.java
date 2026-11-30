package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import net.minecraft.resources.Identifier;
import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

import static net.minecraft.resources.Identifier.isValidNamespace;
import static net.minecraft.resources.Identifier.isValidPath;

public class IdentifierUtil {
    public static boolean isValid(String str) {
        String[] decompose = decompose(str);
        String first = decompose[0];
        String second = decompose[1];
        String namespace = StringUtils.isEmpty(first) ? "minecraft" : first;
        return isValidNamespace(namespace) && isValidPath(second);
    }

    private static String[] decompose(String str) {
        String[] strings = new String[]{"minecraft", str};
        int i = str.indexOf(':');
        if (i >= 0) {
            strings[1] = str.substring(i + 1);
            if (i >= 1) {
                strings[0] = str.substring(0, i);
            }
        }
        return strings;
    }

    public static Identifier modLoc(String str) {
        return Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, str);
    }

    /**
     * 安全读取配置值，配置尚未初始化时返回空
     */
    public static <T> Optional<T> getConfig(IConfigValue<T> value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(value.get());
        } catch (IllegalStateException e) {
            return Optional.empty();
        }
    }

    /**
     * 安全读取列表型配置值，配置尚未初始化时返回空列表
     */
    public static List<? extends String> getConfigList(IConfigValue<List<? extends String>> value) {
        return getConfig(value).orElse(List.of());
    }
}
