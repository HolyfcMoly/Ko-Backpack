// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.backpacked.client.backpack.loader.ModelMetaLoader;
import com.backpacked.client.gui.pip.GuiBackpackRenderer;
import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.client.gui.screen.inventory.BackpackShelfScreen;
import com.backpacked.client.particle.FarmhandPlantParticleGroup;
import com.backpacked.client.renderer.FirstPersonEffectsRenderer;
import com.backpacked.client.renderer.blockentity.BackpackDockRenderer;
import com.backpacked.client.renderer.blockentity.ShelfRenderer;
import com.backpacked.client.renderer.entity.layers.BackpackLayer;
import com.backpacked.client.renderer.entity.layers.VillagerBackpackLayer;
import com.backpacked.client.renderer.entity.state.BackpackRenderState;
import com.backpacked.client.renderer.special.BackpackItemSpecialRenderer;
import com.backpacked.core.ModBlockEntities;
import com.backpacked.core.ModContainers;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.core.ModParticleRenderTypes;
import com.backpacked.network.ClientNetwork;
import com.backpacked.util.Utils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

public class ClientHandler implements ClientModInitializer
{
    public static final RenderStateDataKey<BackpackRenderState> BACKPACK_RENDER_STATE_KEY = RenderStateDataKey.create(() -> Utils.id("backpack_render_state").toString());

    @Override
    public void onInitializeClient()
    {
        ModKeyMappings.init();
        ClientConfig.init();
        ClientNetwork.init();
        ClientBootstrap.earlyInit();
        ClientBootstrap.init();
        OpenModelDeserializer.register();
        ModelLoadingPlugin.register(new BackpackedModelLoadingPlugin());
        var screens = (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
        MenuScreens.register(screens, ModContainers.BACKPACK, BackpackScreen::new);
        MenuScreens.register(screens, ModContainers.MANAGEMENT, BackpackManagementScreen::new);
        MenuScreens.register(screens, ModContainers.BACKPACK_SHELF, BackpackShelfScreen::new);
        var renderers = (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
        BlockEntityRenderers.register(renderers, ModBlockEntities.BACKPACK_SHELF, ShelfRenderer::new);
        BlockEntityRenderers.register(renderers, ModBlockEntities.BACKPACK_DOCK, BackpackDockRenderer::new);
        ParticleGroupRegistry.register(ModParticleRenderTypes.FARMHAND_PLANT, FarmhandPlantParticleGroup::new);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Utils.id("backpack"), BackpackItemSpecialRenderer.Unbaked.MAP_CODEC);
        //BlockRenderLayerMap.putBlock(ModBlocks.BACKPACK_DOCK, ChunkSectionLayer.CUTOUT);
        PictureInPictureRendererRegistry.register(ctx -> new GuiBackpackRenderer());

        // Add backpack layers for player and wandering trader
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if(entityRenderer instanceof WanderingTraderRenderer renderer) {
                registrationHelper.register(new VillagerBackpackLayer(renderer, context.getItemModelResolver()));
            } else if(entityType == EntityTypes.PLAYER) {
                registrationHelper.register(new BackpackLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) entityRenderer));
            }
        });

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(ModelMetaLoader.ID, new ModelMetaLoader());
        LevelRenderEvents.COLLECT_SUBMITS.register(this::collectSubmits);
    }

    private void collectSubmits(LevelSubmitContext context)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.player == null || mc.level == null)
            return;

        if(!mc.options.getCameraType().isFirstPerson())
            return;

        PoseStack stack = context.poseStack();
        SubmitNodeCollector source = context.submitNodeCollector();
        boolean frozen = mc.level.tickRateManager().isEntityFrozen(mc.player);
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(!frozen);
        FirstPersonEffectsRenderer.draw(mc.player, stack, source, partialTick);
    }
}
