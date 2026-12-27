// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack;

import com.mojang.serialization.MapCodec;
import com.backpacked.client.StandaloneModels;
import com.backpacked.util.Utils;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;

public class DefaultRenderer implements BackpackRenderer
{
    public static final Type TYPE = new Type(Utils.id("default"), MapCodec.unit(new DefaultRenderer()));

    @Override
    public void render(BackpackRenderContext context)
    {
        if(context.renderMode().canDrawModels())
        {
            BlockStateModelPart model = StandaloneModels.getModel(context.baseModel());
            if(model != null)
            {
                context.modelRenderer().accept(model);
            }
        }
    }

    @Override
    public Type type()
    {
        return TYPE;
    }
}
