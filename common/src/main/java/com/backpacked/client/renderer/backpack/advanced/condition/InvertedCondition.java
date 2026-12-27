// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.condition;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;

public record InvertedCondition(BaseCondition condition) implements BaseCondition
{
    public static final Type TYPE = new Type(Utils.id("inverted"), RecordCodecBuilder.<InvertedCondition>mapCodec(builder -> builder.group(
        BaseCondition.CODEC.fieldOf("condition").forGetter(conditionSpec -> conditionSpec.condition)
    ).apply(builder, InvertedCondition::new)));

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public boolean test(BackpackRenderContext context)
    {
        return !this.condition.test(context);
    }
}
