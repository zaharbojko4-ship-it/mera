package com.meramera.command;

import com.meramera.ability.FlameAbilities;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

/**
 * Admin / testing commands (operator level 2):
 * <pre>
 *   /meramera grant [players]    - give the power without eating the fruit
 *   /meramera revoke [players]   - take the power away
 * </pre>
 */
public final class MeraCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("meramera")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("grant")
                        .executes(ctx -> run(ctx, List.of(ctx.getSource().getPlayerOrException()), true))
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(ctx -> run(ctx, EntityArgument.getPlayers(ctx, "players"), true))))
                .then(Commands.literal("revoke")
                        .executes(ctx -> run(ctx, List.of(ctx.getSource().getPlayerOrException()), false))
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(ctx -> run(ctx, EntityArgument.getPlayers(ctx, "players"), false)))));
    }

    private static int run(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players, boolean grant)
            throws CommandSyntaxException {
        for (ServerPlayer player : players) {
            FlameAbilities.setPower(player, grant);
        }
        final int count = players.size();
        ctx.getSource().sendSuccess(
                () -> Component.translatable(grant ? "commands.meramera.grant" : "commands.meramera.revoke", count),
                true);
        return count;
    }

    private MeraCommands() {
    }
}
