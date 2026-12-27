// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.augment;

import com.backpacked.common.augment.Augments;

import java.util.function.Consumer;
import java.util.function.Supplier;

@SuppressWarnings("ClassCanBeRecord")
public final class AugmentHolder<T>
{
    private final Supplier<T> supplier;
    private final Consumer<T> updater;
    private final Augments.Position position;
    private final int backpackIndex;

    public AugmentHolder(Supplier<T> supplier, Consumer<T> updater, Augments.Position position, int backpackIndex)
    {
        this.supplier = supplier;
        this.updater = updater;
        this.position = position;
        this.backpackIndex = backpackIndex;
    }

    public T get()
    {
        return this.supplier.get();
    }

    public void update(T updatedAugment)
    {
        this.updater.accept(updatedAugment);
    }

    public Augments.Position position()
    {
        return this.position;
    }

    public int backpackIndex()
    {
        return this.backpackIndex;
    }
}
