// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked;

import com.backpacked.common.WanderingTraderEvents;
import com.backpacked.common.backpack.loader.BackpackLoader;
import com.backpacked.core.*;
import com.backpacked.integration.YoureInGraveDangerSupport;
import com.backpacked.mixin.PoiTypesAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.resource.v1.DataResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class Backpacked implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        ModDataComponents.init();
        ModSounds.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModContainers.init();
        ModAugmentTypes.init();
        ModCreativeTabs.init();
        ModArgumentTypes.init();
        ModAttachments.init();
        Bootstrap.init();
        UseEntityCallback.EVENT.register((player, level, hand, entity, result) ->
        {
            if(!level.isClientSide() && WanderingTraderEvents.onInteract(entity, player))
            {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        DataResourceLoader.get().registerReloadListener(BackpackLoader.ID, BackpackLoader::new);

        // Register shelf poi type and populate the poi state map
        Holder<PoiType> holder = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, ModPointOfInterests.BACKPACK_SHELF.key(), ModPointOfInterests.BACKPACK_SHELF.value());
        holder.value().matchingStates().forEach(state -> PoiTypesAccessor.getPoiMap().put(state, holder));

        if(FabricLoader.getInstance().isModLoaded("yigd"))
        {
            YoureInGraveDangerSupport.init();
        }
    }
}
