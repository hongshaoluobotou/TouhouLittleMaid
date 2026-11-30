package com.github.tartaricacid.touhoulittlemaid.ai.agent.context;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.prompts.MaidContexts;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.prompts.WorldContexts;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.tools.*;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class GameContextRegister {
    private static Map<String, IMaidContext> CONTEXTS = Maps.newLinkedHashMap();
    private static Map<String, ContextCategory> CATEGORIES = Maps.newLinkedHashMap();

    // 在 init() 末尾根据 CATEGORIES 预计算，避免每次聊天/工具参数构建时重复过滤 + 产生新 List
    private static List<ContextCategory> PROMPT_CATEGORIES = List.of();
    private static List<ContextCategory> TOOL_CATEGORIES = List.of();

    public static void init() {
        CONTEXTS.clear();
        CATEGORIES.clear();

        GameContextRegister register = new GameContextRegister();

        WorldContexts.registerAll(register);
        EquipmentMaidContexts.registerAll(register);
        UserContexts.registerAll(register);
        MaidContexts.registerAll(register);
        EffectsMaidContexts.registerAll(register);
        PositionMaidContexts.registerAll(register);
        NearbyEntityMaidContexts.registerAll(register);

        for (ILittleMaid littleMaid : TouhouLittleMaid.EXTENSIONS) {
            littleMaid.registerAIMaidContext(register);
        }

        CONTEXTS = ImmutableMap.copyOf(CONTEXTS);
        CATEGORIES = ImmutableMap.copyOf(CATEGORIES);
        // 注册完成后缓存过滤结果：prompt/tool 分类列表在每次聊天请求和 query_game_context 工具参数构建时都会被用到
        PROMPT_CATEGORIES = CATEGORIES.values().stream()
                .filter(ContextCategory::isPromptContext)
                .filter(c -> !c.contextKeys().isEmpty())
                .toList();
        TOOL_CATEGORIES = CATEGORIES.values().stream()
                .filter(c -> !c.isPromptContext())
                .filter(c -> !c.contextKeys().isEmpty())
                .toList();
    }

    /**
     * 注册一个上下文分类。
     * <p>
     * 分类应尽量保持语义稳定，便于模型通过 tool 只加载当前所需的一类上下文，
     * 从而减少 token 占用并提升上下文选择的可预测性。
     *
     * @param categoryId      分类唯一标识，如 {@code world}、{@code equipment}、{@code owner}
     * @param categorySummary 分类摘要，会展示给模型用于选择分类
     * @param promptContext   如果此属性为 true，则此上下文会在 user 每次对话时，注入 user 消息的开头，作为对话上下文的一部分提供给模型。
     *                        适用于对话中经常需要但又不太占 token 的上下文。<br>
     *                        注意：如果一个分类被标记为 prompt context，那么它将不存在于 query_game_context 工具中
     */
    public void registerCategory(String categoryId, String categorySummary, boolean promptContext) {
        CATEGORIES.put(categoryId, new ContextCategory(categoryId, categorySummary, promptContext));
    }

    /**
     * 将一个上下文项注册到已存在的分类中。
     * <p>
     * 调用前必须先通过 {@link #registerCategory(String, String, boolean)} 注册分类，或者使用已经注册过的分类
     * 否则会抛出异常。没有上下文项的分类不会出现在 maid_context skill 提供给模型的可选分类列表中。
     *
     * @param categoryId 分类唯一标识
     * @param context    上下文项
     */
    public void registerContext(String categoryId, IMaidContext context) {
        if (CONTEXTS.containsKey(context.key())) {
            throw new IllegalArgumentException("Duplicate maid context key: " + context.key());
        }

        ContextCategory category = CATEGORIES.get(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Unknown maid context category id: " + categoryId);
        }

        category.addContextKey(context.key());
        CONTEXTS.put(context.key(), context);
    }

    public static boolean hasCategory(String categoryId) {
        return CATEGORIES.containsKey(categoryId);
    }

    public static List<ContextCategory> allToolCategories() {
        return TOOL_CATEGORIES;
    }

    public static List<ContextCategory> allPromptCategories() {
        return PROMPT_CATEGORIES;
    }

    public static List<String> getContext(String categoryId, EntityMaid maid) {
        ContextCategory category = CATEGORIES.get(categoryId);
        if (category == null) {
            return Collections.emptyList();
        }
        // 直接用 contextKeys 迭代，避免 stream 包装带来的中间 Spliterator 分配
        List<String> result = Lists.newArrayList();
        for (String key : category.contextKeys()) {
            IMaidContext context = CONTEXTS.get(key);
            if (context == null) {
                continue;
            }
            String value = context.getValue(maid);
            if (StringUtils.isNotBlank(value)) {
                result.add("- %s: %s".formatted(context.label(), value));
            }
        }
        return result;
    }

    public static List<String> getContextKeys(String categoryId) {
        if (!CATEGORIES.containsKey(categoryId)) {
            return Collections.emptyList();
        }
        ContextCategory category = CATEGORIES.get(categoryId);
        return category.contextKeys().stream().toList();
    }
}
