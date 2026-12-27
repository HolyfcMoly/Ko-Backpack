// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import com.backpacked.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import java.util.function.Supplier;

public record PointOfInterest(ResourceKey<PoiType> key, Supplier<PoiType> supplier)
{
    public PointOfInterest(String name, Supplier<PoiType> supplier)
    {
        this(ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Utils.id(name)), supplier);
    }

    public PoiType value()
    {
        return this.supplier.get();
    }

    @Override
    public boolean equals(Object candidate)
    {
        if(candidate == null || this.getClass() != candidate.getClass()) return false;
        PointOfInterest other = (PointOfInterest) candidate;
        return this.key.equals(other.key);
    }

    @Override
    public int hashCode()
    {
        return this.key.hashCode();
    }
}
