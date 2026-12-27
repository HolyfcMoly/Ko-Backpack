// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.command.arguments.BackpackArgument;
import com.backpacked.util.Utils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModArgumentTypes
{
    public static void init()
    {
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, Utils.id("backpack"), BackpackArgument.TYPE);
    }
}
