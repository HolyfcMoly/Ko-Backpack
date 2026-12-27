// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class StandaloneModels
{
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final QuadInstance QUAD_INSTANCE = new QuadInstance();

    private static volatile Map<Identifier, ExtraModelKey<BlockStateModelPart>> models = Map.of();

    public static void init(Map<Identifier, ExtraModelKey<BlockStateModelPart>> models)
    {
        StandaloneModels.models = Map.copyOf(models);
    }

    @Nullable
    public static BlockStateModelPart getModel(Identifier id)
    {
        ExtraModelKey<BlockStateModelPart> key = models.get(id);
        return key != null ? Minecraft.getInstance().getModelManager().getModel(key) : null;
    }

    public static void submitDraw(SubmitNodeCollector collector, BlockStateModelPart model, PoseStack pose, int light, int overlay)
    {
        RenderType sheet = (model.materialFlags() & BakedQuad.FLAG_TRANSLUCENT) != 0 ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockItemSheet();
        collector.submitCustomGeometry(pose, sheet, (last, consumer) -> {
            for(Direction direction : DIRECTIONS)
                putQuads(last, consumer, model.getQuads(direction), light, overlay);
            putQuads(last, consumer, model.getQuads(null), light, overlay);
        });
    }

    private static void putQuads(PoseStack.Pose pose, VertexConsumer consumer, List<BakedQuad> quads, int light, int overlay)
    {
        QUAD_INSTANCE.setLightCoords(light);
        QUAD_INSTANCE.setOverlayCoords(overlay);
        QUAD_INSTANCE.setColor(0xFFFFFFFF);
        for(BakedQuad quad : quads)
        {
            consumer.putBakedQuad(pose, quad, QUAD_INSTANCE);
        }
    }
}
