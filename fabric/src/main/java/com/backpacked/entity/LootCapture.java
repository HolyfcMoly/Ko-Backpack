// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.entity;

import net.minecraft.server.level.ServerPlayer;

public interface LootCapture
{
    void ko_backpacked$StartCapturingDrop(ServerPlayer player);

    void ko_backpacked$EndCapturingDrop();
}
