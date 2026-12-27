// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event.entity;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;

@FunctionalInterface
public interface ExploreUpdate
{
    void handle(ResourceKey<Biome> key, Player player);
}
