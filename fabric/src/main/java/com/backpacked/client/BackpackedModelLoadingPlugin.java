// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public class BackpackedModelLoadingPlugin implements ModelLoadingPlugin
{
    @Override
    public void initialize(Context context)
    {
        Map<Identifier, ExtraModelKey<BlockStateModelPart>> keys = new HashMap<>();
        Minecraft.getInstance().getResourceManager().listResources("models/ko_backpacked", location -> location.getPath().endsWith(".json")).keySet().forEach(id -> {
            String path = id.getPath().substring("models/".length(), id.getPath().length() - ".json".length());
            Identifier modelId = Identifier.fromNamespaceAndPath(id.getNamespace(), path);
            ExtraModelKey<BlockStateModelPart> key = ExtraModelKey.create(modelId::toString);
            context.addModel(key, new StandaloneModel(modelId));
            keys.put(modelId, key);
        });
        StandaloneModels.init(keys);
    }

    private record StandaloneModel(Identifier id) implements UnbakedExtraModel<BlockStateModelPart>
    {
        @Override
        public BlockStateModelPart bake(ModelBaker baker)
        {
            ResolvedModel model = baker.getModel(this.id);
            TextureSlots textures = model.getTopTextureSlots();
            return new SimpleModelWrapper(model.bakeTopGeometry(textures, baker, BlockModelRotation.IDENTITY), model.getTopAmbientOcclusion(), model.resolveParticleMaterial(textures, baker));
        }

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            resolver.markDependency(this.id);
        }
    }
}
