// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.command.FlushRecallQueueCommand;
import com.backpacked.common.command.ForceRecallCommand;
import com.backpacked.common.command.UnlockBackpackCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class ModCommands
{
    public static void init()
    {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) ->
        {
            UnlockBackpackCommand.register(dispatcher);
            FlushRecallQueueCommand.register(dispatcher);
            ForceRecallCommand.register(dispatcher);
        });
    }
}
