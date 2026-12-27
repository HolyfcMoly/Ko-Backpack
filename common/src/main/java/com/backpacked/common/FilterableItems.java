// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import net.minecraft.world.item.Item;

public interface FilterableItems<T extends FilterableItems<T>>
{
    T addItemFilter(Item filterItem);

    T removeItemFilter(Item filterItem);

    boolean isFilteringItem(Item filterItem);

    boolean isFilterFull();
}
