// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory;

import org.jetbrains.annotations.Nullable;

import java.util.stream.Stream;

public interface BackpackedInventoryAccess
{
    int ko_backpacked$GetBackpackInventoryCount();

    @Nullable
    BackpackInventory ko_backpacked$GetBackpackInventory(int index);

    Stream<BackpackInventory> ko_backpacked$streamNonNullBackpackInventories();

    /**
     * Writes the live inventories into the equipped backpack items. Must be called before a
     * backpack leaves the player or is serialised, otherwise the latest changes are lost.
     */
    void ko_backpacked$SaveBackpackInventories();
}
