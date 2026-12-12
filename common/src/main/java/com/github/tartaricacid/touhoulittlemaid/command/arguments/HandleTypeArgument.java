package com.github.tartaricacid.touhoulittlemaid.command.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
//#if MC<260400
import net.minecraft.commands.SharedSuggestionProvider;
//#endif
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 标准字符串参数的操作类型补全与服务端校验，不注册自定义网络参数类型。
 */
public final class HandleTypeArgument {
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
            (obj) -> Component.translatable("argument.touhou_little_maid.handle_type.invalid", obj));
    private static final List<String> HANDLE_TYPES = List.of("set", "add", "min");

    private HandleTypeArgument() {
    }

    public static String getType(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        String arg = context.getArgument(name, String.class);
        if (HANDLE_TYPES.contains(arg)) {
            return arg;
        }
        throw ERROR_INVALID_VALUE.create(arg);
    }

    public static SuggestionProvider<CommandSourceStack> suggestions() {
        //#if MC<260400
        return HandleTypeArgument::listSuggestions;
        //#else
        return new net.minecraft.commands.suggestions.SuggestLiteralString(HANDLE_TYPES).toBrigadier();
        //#endif
    }

    //#if MC<260400
    public static <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(HANDLE_TYPES, builder);
    }
    //#endif
}
