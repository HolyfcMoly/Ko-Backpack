// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.value;

import com.mojang.serialization.MapCodec;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;

public class TickCountValue implements Value
{
    public static final Type TYPE = new Type(Utils.id("tick_count"), MapCodec.unit(new TickCountValue()));

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public double get(BackpackRenderContext context)
    {
        return context.tickCount() + context.partialTick();
    }
}
