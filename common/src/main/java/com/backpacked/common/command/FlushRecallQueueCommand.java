// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.backpacked.common.augment.data.Recall;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;

public class FlushRecallQueueCommand
{
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("ko_backpacked:flush_recall_queue").requires(source -> {
            return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        }).executes(context -> {
            MinecraftServer server = context.getSource().getServer();
            int[] count = {0};
            server.getAllLevels().forEach(serverLevel -> {
                count[0] += ((Recall.Access) serverLevel).ko_backpacked$getRecall().flushAllQueues(server);
            });
            context.getSource().sendSuccess(() -> Component.translatable("commands.ko_backpacked.flush_recall_queue", count[0]), false);
            return 1;
        }));
    }
}
