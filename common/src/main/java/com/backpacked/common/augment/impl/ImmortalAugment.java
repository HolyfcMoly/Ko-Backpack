// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless immortal augment. Both codecs resolve to the shared instance. */
public record ImmortalAugment() implements Augment<ImmortalAugment>
{
    public static final ImmortalAugment INSTANCE = new ImmortalAugment();
    public static final AugmentType<ImmortalAugment> TYPE = new AugmentType<>(
        Utils.id("immortal"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<ImmortalAugment> type()
    {
        return TYPE;
    }
}
