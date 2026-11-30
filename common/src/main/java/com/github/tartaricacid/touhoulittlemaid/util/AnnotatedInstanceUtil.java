package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * Copy from https://github.com/mezz/JustEnoughItems/blob/1.16/src/main/java/mezz/jei/util/AnnotatedInstanceUtil.java
 */
public final class AnnotatedInstanceUtil {
    public static List<ILittleMaid> getModExtensions() {
        return getInstances(LittleMaidExtension.class, ILittleMaid.class);
    }

    @SuppressWarnings("SameParameterValue")
    private static <T> List<T> getInstances(Class<?> annotationClass, Class<T> instanceClass) {
        // 由各加载器扫描所有模组中标注了该注解的类
        Iterable<String> extensionClassNames = Platform.get().getAnnotatedClassNames(annotationClass);
        List<T> instances = new ArrayList<>();
        for (String className : extensionClassNames) {
            try {
                Class<?> asmClass = Class.forName(className);
                Class<? extends T> asmInstanceClass = asmClass.asSubclass(instanceClass);
                T instance = asmInstanceClass.newInstance();
                instances.add(instance);
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | LinkageError e) {
                TouhouLittleMaid.LOGGER.error("Failed to load: {}", className, e);
            }
        }
        return instances;
    }
}
