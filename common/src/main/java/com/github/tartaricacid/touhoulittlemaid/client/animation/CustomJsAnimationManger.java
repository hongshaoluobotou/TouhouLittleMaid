package com.github.tartaricacid.touhoulittlemaid.client.animation;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.resource.accessor.ResourceAccessor;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.IModelInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;
import org.apache.commons.io.IOUtils;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.annotation.Nullable;
import javax.script.Bindings;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 自定义 JS 动画管理器。
 *
 * <p>上游通过 {@code Path}/{@code ZipFile} 读脚本；本分支统一走 {@link ResourceAccessor}，
 * 这样文件夹与 zip 两种模型包共用同一套读取逻辑。
 *
 * <p>脚本由 Nashorn 求值，约定导出一个包含 {@code animation(...)} 方法的对象；
 * 26.3 的渲染是 render-state + 延迟 submit，脚本不再拿到即时 poseStack，
 * 因此这里不提供 {@code GlWrapper} 的 poseStack 操作（脚本若调用会由异常兜底并移除该动画）。
 */
public final class CustomJsAnimationManger {
    public static final ScriptEngine NASHORN = new NashornScriptEngineFactory().getScriptEngine();
    private static final Map<Identifier, Object> CUSTOM_ANIMATION_MAP = Maps.newHashMap();

    @Nullable
    public static List<Object> getCustomAnimation(ResourceAccessor accessor, IModelInfo item) {
        List<Identifier> ids = item.getAnimation();
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        List<Object> animations = Lists.newArrayList();
        for (Identifier id : ids) {
            Object animation = getCustomAnimation(accessor, id);
            if (animation != null) {
                animations.add(animation);
            }
        }
        return animations;
    }

    @Nullable
    private static Object getCustomAnimation(ResourceAccessor accessor, @Nullable Identifier id) {
        if (id == null) {
            return null;
        }
        if (CUSTOM_ANIMATION_MAP.containsKey(id)) {
            return CUSTOM_ANIMATION_MAP.get(id);
        }
        String path = CustomPackLoader.assetPath(id);
        if (!accessor.exists(path)) {
            return null;
        }
        try (InputStream stream = accessor.open(path)) {
            Bindings bindings = NASHORN.createBindings();
            Object scriptObject = NASHORN.eval(IOUtils.toString(stream, StandardCharsets.UTF_8), bindings);
            CUSTOM_ANIMATION_MAP.put(id, scriptObject);
            return scriptObject;
        } catch (IOException | ScriptException e) {
            TouhouLittleMaid.LOGGER.error("Failed to load custom animation {}", id, e);
        }
        return null;
    }

    public static void clearAll() {
        CUSTOM_ANIMATION_MAP.clear();
    }
}
