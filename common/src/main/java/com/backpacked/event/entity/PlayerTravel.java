// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event.entity;

import com.backpacked.common.MovementType;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerTravel
{
    void handle(ServerPlayer player, double distance, MovementType type);
}
