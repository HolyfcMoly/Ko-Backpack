// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory.container.slot;

import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.container.UnlockableController;
import net.minecraft.world.Container;

public class BackpackSlot extends UnlockableSlot
{
    public BackpackSlot(UnlockableController controller, Container container, int index, int x, int y)
    {
        super(controller, container, index, x, y);
        this.setPredicate(BackpackInventory::isAllowedItem);
    }
}
