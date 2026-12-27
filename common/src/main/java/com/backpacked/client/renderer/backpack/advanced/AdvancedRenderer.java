// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.client.renderer.backpack.BackpackRenderer;
import com.backpacked.client.renderer.backpack.advanced.function.BaseFunction;
import com.backpacked.util.Utils;

import java.util.List;

public record AdvancedRenderer(List<BaseFunction> functions) implements BackpackRenderer
{
    public static final Type TYPE = new Type(
        Utils.id("advanced"),
        RecordCodecBuilder.<AdvancedRenderer>mapCodec(builder -> builder.group(
            BaseFunction.CODEC.listOf().fieldOf("functions").forGetter(renderer -> renderer.functions)
        ).apply(builder, AdvancedRenderer::new))
    );

    @Override
    public void render(BackpackRenderContext context)
    {
        PoseStack pose = context.pose();
        pose.pushPose();
        this.functions.forEach(function -> function.apply(context));
        pose.popPose();
    }

    @Override
    public Type type()
    {
        return TYPE;
    }
}
