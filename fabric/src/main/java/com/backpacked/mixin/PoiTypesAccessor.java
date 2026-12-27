// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Exposes the block-state lookup maintained by the game for points of interest. */
@Mixin(PoiTypes.class)
public interface PoiTypesAccessor
{
    @Accessor("TYPE_BY_STATE")
    static Map<BlockState, Holder<PoiType>> getPoiMap()
    {
        throw new UnsupportedOperationException();
    }
}
