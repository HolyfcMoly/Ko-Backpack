// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.backpacked.common.augment.data.Recall;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;

public class ForceRecallCommand
{
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("ko_backpacked:force_recall").requires(source -> {
            return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        }).executes(context -> {
            MinecraftServer server = context.getSource().getServer();
            server.getAllLevels().forEach(serverLevel -> {
                ((Recall.Access) serverLevel).ko_backpacked$getRecall().forceNextRun();
            });
            context.getSource().sendSuccess(() -> Component.translatable("commands.ko_backpacked.force_recall"), false);
            return 1;
        }));
    }
}
