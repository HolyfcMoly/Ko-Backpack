// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;

@FunctionalInterface
public interface BredAnimal
{
    void handle(Animal first, Animal second, ServerPlayer player);
}
