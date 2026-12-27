// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.backpacked.common.backpack.Backpack;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.common.command.arguments.BackpackArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;

public class UnlockBackpackCommand
{
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("ko_backpacked:unlock_backpack").requires(source -> {
            return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        }).then(Commands.argument("backpack", BackpackArgument.backpacks()).executes(context -> {
            Backpack backpack = context.getArgument("backpack", Backpack.class);
            BackpackManager.instance().unlockBackpack(context.getSource().getPlayerOrException(), backpack.getId());
            return 1;
        })));
    }
}
