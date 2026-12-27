// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.backpacked.client.ClientRegistry;
import com.backpacked.client.StandaloneModels;
import com.backpacked.client.backpack.ClientBackpack;
import com.backpacked.client.backpack.ModelMeta;
import com.backpacked.client.renderer.backpack.BackpackRenderContext;
import com.backpacked.client.renderer.backpack.BackpackRenderer;
import com.backpacked.client.renderer.backpack.RenderMode;
import com.backpacked.client.renderer.backpack.Scene;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModDataComponents;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class BackpackItemSpecialRenderer implements SpecialModelRenderer<BackpackItemSpecialRenderer.CosmeticData>
{
    private static final BackpackItemSpecialRenderer INSTANCE = new BackpackItemSpecialRenderer();

    public static ItemDisplayContext contextWhenExtracting = ItemDisplayContext.NONE;

    @Override
    public void submit(@Nullable CosmeticData data, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean unknown1, int unknown2)
    {
        if(data == null)
            return;

        pose.translate(0.5, 0.5, 0.5);
        data.display.getTransform(data.context).apply(false, pose.last());
        pose.translate(0.5, 0.5, 0.5);

        BackpackRenderer renderer = data.renderer;
        if(renderer != null)
        {
            BackpackRenderContext context = new BackpackRenderContext(
                Scene.ITEM,
                RenderMode.MODELS_ONLY,
                pose,
                data.baseModel,
                data.strapsModel,
                null,
                null,
                0,
                light,
                data.tickCount,
                data.partialTick,
                model -> {
                    pose.pushPose();
                    pose.translate(-0.5F, -0.5F, -0.5F);
                    StandaloneModels.submitDraw(collector, model, pose, light, overlay);
                    pose.popPose();
                });
            renderer.render(context);
        }
        else
        {
            BlockStateModelPart model = StandaloneModels.getModel(data.baseModel);
            if(model != null)
            {
                pose.pushPose();
                pose.translate(-0.5F, -0.5F, -0.5F);
                StandaloneModels.submitDraw(collector, model, pose, light, overlay);
                pose.popPose();
            }
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer)
    {
        // Restores the old offset for items rendered on the ground
        // This means the backpack will match the Blockbench preview
        float offset = 0.3125F;
        consumer.accept(new Vector3f(0, offset, 0));
    }

    @Override
    public @Nullable CosmeticData extractArgument(ItemStack stack)
    {
        CosmeticProperties properties = stack.getOrDefault(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT);
        Identifier cosmeticId = properties.cosmetic().orElse(BackpackManager.getDefaultOrFallbackCosmetic());
        ClientBackpack backpack = ClientRegistry.instance().getBackpackOrDefault(cosmeticId);
        if(backpack == null)
            return null;

        // TODO This is safe for now since it runs on main thread, check back on this in a future update
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int tickCount = minecraft.player != null ? minecraft.player.tickCount : 0;

        ModelMeta meta = backpack.getModelMeta();
        BackpackRenderer renderer = meta.renderer().orElse(null);
        return new CosmeticData(renderer, backpack.getBaseModel(), backpack.getStrapsModel(), meta.display(), contextWhenExtracting, tickCount, partialTick);
    }

    public record CosmeticData(BackpackRenderer renderer, Identifier baseModel, Identifier strapsModel, ItemTransforms display, ItemDisplayContext context, int tickCount, float partialTick) { }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<BackpackItemSpecialRenderer.CosmeticData>
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<BackpackItemSpecialRenderer.CosmeticData> bake(BakingContext bakingContext)
        {
            return INSTANCE;
        }

        @Override
        public MapCodec<? extends SpecialModelRenderer.Unbaked<BackpackItemSpecialRenderer.CosmeticData>> type()
        {
            return MAP_CODEC;
        }
    }
}
