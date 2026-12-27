// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event.block;

import com.backpacked.common.BlockSnapshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface MinedBlock
{
    void handle(BlockSnapshot snapshot, ItemStack stack, ServerPlayer player);

    @FunctionalInterface
    interface CaptureTag
    {
        boolean handle(ServerPlayer player);
    }
}
