// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.function;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.StandaloneModels;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.util.Utils;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3fc;

import java.util.Optional;

public record DrawModelFunction(Identifier model, Optional<Vector3fc> origin) implements BaseFunction
{
    public static final Type TYPE = new Type(
        Utils.id("draw_model"),
        RecordCodecBuilder.<DrawModelFunction>mapCodec(builder -> builder.group(
            Identifier.CODEC.fieldOf("model").forGetter(o -> o.model),
            ExtraCodecs.VECTOR3F.optionalFieldOf("origin").forGetter(DrawModelFunction::origin)
        ).apply(builder, DrawModelFunction::new))
    );

    @Override
    public Type type()
    {
        return TYPE;
    }

    @Override
    public void apply(BackpackRenderContext context)
    {
        if(context.renderMode().canDrawModels())
        {
            BlockStateModelPart model = StandaloneModels.getModel(this.model);
            if(model != null)
            {
                context.modelRenderer().accept(model);
            }
        }
    }
}
