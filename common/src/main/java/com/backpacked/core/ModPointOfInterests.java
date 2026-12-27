// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.backpacked.common.PointOfInterest;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import java.util.stream.Stream;

public class ModPointOfInterests
{
    public static final PointOfInterest BACKPACK_SHELF = new PointOfInterest("backpack_shelf", Suppliers.memoize(() -> {
        var states = Stream.of(ModBlocks.OAK_BACKPACK_SHELF, ModBlocks.SPRUCE_BACKPACK_SHELF, ModBlocks.BIRCH_BACKPACK_SHELF, ModBlocks.JUNGLE_BACKPACK_SHELF, ModBlocks.DARK_OAK_BACKPACK_SHELF, ModBlocks.ACACIA_BACKPACK_SHELF, ModBlocks.CRIMSON_BACKPACK_SHELF, ModBlocks.WARPED_BACKPACK_SHELF, ModBlocks.CHERRY_BACKPACK_SHELF, ModBlocks.PALE_OAK_BACKPACK_SHELF)
            .flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
            .collect(ImmutableSet.toImmutableSet());
        return new PoiType(states, 16, 1);
    }));
}
