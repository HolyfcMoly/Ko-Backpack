// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.value;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;

import java.util.List;

public record ExpressionValue(List<Operation> operations) implements Value
{
    public static final Type TYPE = new Type(
        Utils.id("expression"),
        RecordCodecBuilder.<ExpressionValue>mapCodec(builder -> builder.group(
            Operation.CODEC.listOf().fieldOf("operations").forGetter(o -> o.operations)
        ).apply(builder, ExpressionValue::new))
    );

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public double get(BackpackRenderContext context)
    {
        double accumulator = 0;
        for(Operation op : this.operations)
        {
            accumulator = op.operator().function().apply(accumulator, op.source().get(context));
        }
        return accumulator;
    }

    public record Operation(Value source, Operator operator)
    {
        public static final Codec<Operation> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Value.EITHER_CODEC.fieldOf("value").forGetter(o -> o.source),
            Operator.CODEC.fieldOf("op").orElse(Operator.LAST).forGetter(o -> o.operator)
        ).apply(builder, Operation::new));
    }
}
