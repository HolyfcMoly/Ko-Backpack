// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.mojang.brigadier.CommandDispatcher;
import com.backpacked.common.command.FlushRecallQueueCommand;
import com.backpacked.common.command.ForceRecallCommand;
import com.backpacked.common.command.UnlockBackpackCommand;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandSourceStack;

public class ModCommands
{
    public static void init()
    {
        ServerLifecycleEvents.SERVER_STARTING.register(server ->
        {
            CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
            UnlockBackpackCommand.register(dispatcher);
            FlushRecallQueueCommand.register(dispatcher);
            ForceRecallCommand.register(dispatcher);
        });
    }
}
