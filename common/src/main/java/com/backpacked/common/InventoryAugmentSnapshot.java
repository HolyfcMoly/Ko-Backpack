// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import com.backpacked.common.augment.Augment;
import com.backpacked.inventory.BackpackInventory;

/** Pairs an inventory with the one or two augments needed by an operation. */
public interface InventoryAugmentSnapshot
{
    BackpackInventory inventory();

    record One<T extends Augment<T>>(BackpackInventory inventory, T augment) implements InventoryAugmentSnapshot {}

    record Two<T extends Augment<T>, R extends Augment<R>>(BackpackInventory inventory, T firstAugment, R secondAugment) implements InventoryAugmentSnapshot {}
}
