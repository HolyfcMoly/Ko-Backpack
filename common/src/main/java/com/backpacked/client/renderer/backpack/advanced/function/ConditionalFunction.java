// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.function;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.client.renderer.backpack.advanced.condition.BaseCondition;
import com.backpacked.util.Utils;

import java.util.List;

public record ConditionalFunction(BaseCondition condition, List<BaseFunction> functions) implements BaseFunction
{
    public static final Type TYPE = new Type(
        Utils.id("conditional"),
        RecordCodecBuilder.<ConditionalFunction>mapCodec(builder -> builder.group(
            BaseCondition.CODEC.fieldOf("condition").forGetter(conditional -> conditional.condition),
            BaseFunction.CODEC.listOf().fieldOf("functions").forGetter(conditional -> conditional.functions)
        ).apply(builder, ConditionalFunction::new))
    );

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public void apply(BackpackRenderContext context)
    {
        if(this.condition.test(context))
        {
            for(BaseFunction function : this.functions)
            {
                function.apply(context);
            }
        }
    }
}
