// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.condition;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;

public record AndCondition(BaseCondition first, BaseCondition second) implements BaseCondition
{
    public static final Type TYPE = new Type(Utils.id("and"), RecordCodecBuilder.<AndCondition>mapCodec(builder -> builder.group(
        BaseCondition.CODEC.fieldOf("first").forGetter(conditionSpec -> conditionSpec.first),
        BaseCondition.CODEC.fieldOf("second").forGetter(conditionSpec -> conditionSpec.second)
    ).apply(builder, AndCondition::new)));

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public boolean test(BackpackRenderContext context)
    {
        return this.first.test(context) && this.second.test(context);
    }
}
