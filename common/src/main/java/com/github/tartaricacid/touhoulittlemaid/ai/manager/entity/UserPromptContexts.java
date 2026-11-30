package com.github.tartaricacid.touhoulittlemaid.ai.manager.entity;

import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.GameContextRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 在用户每次主动对话前，在开头插入一小段上下文
 */
public class UserPromptContexts {
    public static final String CONTEXT_START = "<context>";
    public static final String CONTEXT_END = "</context>";
    public static final Pattern CONTEXT_REG = Pattern.compile(CONTEXT_START + "[\\s\\S]*?" + CONTEXT_END);

    public static String removeContext(String message) {
        if (message.startsWith(CONTEXT_START) && message.contains(CONTEXT_END)) {
            return CONTEXT_REG.matcher(message).replaceFirst("").trim();
        }
        return message;
    }

    public static String addContext(EntityMaid maid, String userMsg) {
        StringBuilder builder = new StringBuilder();

        builder.append(CONTEXT_START);
        appendContext(builder, maid);
        builder.append(CONTEXT_END);

        builder.append("\n");
        builder.append(userMsg);

        return builder.toString();
    }

    private static void appendContext(StringBuilder builder, EntityMaid maid) {
        // 每次聊天都会在 user 消息开头注入所有 prompt context，这里避免 stream / String.join 产生的额外集合分配
        for (var category : GameContextRegister.allPromptCategories()) {
            List<String> context = GameContextRegister.getContext(category.id(), maid);
            if (!context.isEmpty()) {
                builder.append(StringUtils.join(context, ", ")).append("\n");
            }
        }
    }
}
