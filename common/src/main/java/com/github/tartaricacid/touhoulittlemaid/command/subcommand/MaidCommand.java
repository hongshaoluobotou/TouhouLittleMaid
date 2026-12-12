package com.github.tartaricacid.touhoulittlemaid.command.subcommand;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.function.Consumer;

//#if MC<260400
import static com.mojang.brigadier.arguments.BoolArgumentType.bool;
import static com.mojang.brigadier.arguments.BoolArgumentType.getBool;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//#else
import static net.minecraft.commands.arguments.BooleanArgument.bool;
import static net.minecraft.commands.arguments.BooleanArgument.getBool;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
import static net.minecraft.commands.arguments.IntegerArgument.integer;
//#endif

public class MaidCommand {
    private static final String MAID_NAME = "maid";
    private static final String TARGETS_NAME = "targets";

    private static final String NO_AI_NAME = "no_ai";
    private static final String XP = "xp";

    private static final String RESULT_NAME = "result";

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        LiteralArgumentBuilder<CommandSourceStack> pack = Commands.literal(MAID_NAME);
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> targets = Commands.argument(TARGETS_NAME, EntityArgument.entities());

        LiteralArgumentBuilder<CommandSourceStack> noAi = Commands.literal(NO_AI_NAME);
        LiteralArgumentBuilder<CommandSourceStack> xp = Commands.literal(XP);

        RequiredArgumentBuilder<CommandSourceStack, Boolean> booleanResult = Commands.argument(RESULT_NAME, bool());
        RequiredArgumentBuilder<CommandSourceStack, Integer> intResult = Commands.argument(RESULT_NAME, integer());

        pack.then(targets.then(noAi.then(booleanResult.executes(MaidCommand::handleMaidNoAi))));
        pack.then(targets.then(xp.then(intResult.executes(MaidCommand::handleMaidXp))));

        return pack;
    }

    private static int handleMaidNoAi(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        boolean noAi = getBool(context, RESULT_NAME);
        int count = updateMaids(context, maid -> maid.setNoAi(noAi));
        context.getSource().sendSuccess(() -> Component.translatable(
                "commands.touhou_little_maid.maid.no_ai.success", count, String.valueOf(noAi)), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int handleMaidXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        int xpCount = getInteger(context, RESULT_NAME);
        int count = updateMaids(context, maid -> maid.setExperience(xpCount));
        context.getSource().sendSuccess(() -> Component.translatable(
                "commands.touhou_little_maid.maid.xp.success", count, String.valueOf(xpCount)), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int updateMaids(CommandContext<CommandSourceStack> context, Consumer<EntityMaid> update) throws CommandSyntaxException {
        int count = 0;
        for (Entity entity : EntityArgument.getEntities(context, TARGETS_NAME)) {
            if (entity instanceof EntityMaid maid) {
                update.accept(maid);
                count++;
            }
        }
        return count;
    }
}
