// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.value;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;

public record AndValue(Value first, Value second, Operator operator) implements Value
{
    public static final Type TYPE = new Type(
        Utils.id("and"),
        RecordCodecBuilder.<AndValue>mapCodec(builder -> builder.group(
            Value.EITHER_CODEC.fieldOf("first").forGetter(combinedValue -> combinedValue.first),
            Value.EITHER_CODEC.fieldOf("second").forGetter(combinedValue -> combinedValue.second),
            Operator.CODEC.fieldOf("op").orElse(Operator.ADD).forGetter(combinedValue -> combinedValue.operator)
        ).apply(builder, AndValue::new))
    );

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public double get(BackpackRenderContext context)
    {
        return this.operator.function().apply(this.first.get(context), this.second.get(context));
    }
}
