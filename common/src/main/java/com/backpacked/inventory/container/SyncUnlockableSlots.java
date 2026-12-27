// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory.container;

import com.backpacked.inventory.container.slot.UnlockableSlot;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface SyncUnlockableSlots
{
    /**
     * Handles syncing unlocked slots after they were just unlocked by a player.
     *
     * @param player the player that unlocked the slots
     * @param newlyUnlockedSlots a list of slots that were unlocked
     */
    void handleSyncSlots(ServerPlayer player, List<UnlockableSlot> newlyUnlockedSlots);
}
