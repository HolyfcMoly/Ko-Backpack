// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.command.arguments.BackpackArgument;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;

public class ModArgumentTypes
{
    public static void init()
    {
        ArgumentTypeRegistry.registerArgumentType(Utils.id("backpack"), BackpackArgument.class, SingletonArgumentInfo.contextFree(BackpackArgument::backpacks));
    }
}
