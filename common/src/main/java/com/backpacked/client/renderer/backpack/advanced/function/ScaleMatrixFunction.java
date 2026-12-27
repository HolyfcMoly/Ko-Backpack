// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.client.renderer.backpack.advanced.value.Value;
import com.backpacked.util.Utils;

public record ScaleMatrixFunction(Value x, Value y, Value z) implements BaseFunction
{
    public static final Type TYPE = new Type(
        Utils.id("scale_matrix"),
        RecordCodecBuilder.<ScaleMatrixFunction>mapCodec(builder -> builder.group(
            Value.EITHER_CODEC.fieldOf("x").orElse(Value.ZERO).forGetter(o -> o.x),
            Value.EITHER_CODEC.fieldOf("y").orElse(Value.ZERO).forGetter(o -> o.y),
            Value.EITHER_CODEC.fieldOf("z").orElse(Value.ZERO).forGetter(o -> o.z)
        ).apply(builder, ScaleMatrixFunction::new))
    );

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public void apply(BackpackRenderContext context)
    {
        double x = this.x.get(context);
        double y = this.y.get(context);
        double z = this.z.get(context);
        PoseStack pose = context.pose();
        pose.scale((float) x, (float) y, (float) z);
    }
}
