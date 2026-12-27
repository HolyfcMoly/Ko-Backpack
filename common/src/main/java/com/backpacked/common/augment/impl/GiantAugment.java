// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless giant augment. Both codecs resolve to the shared instance. */
public record GiantAugment() implements Augment<GiantAugment>
{
    public static final GiantAugment INSTANCE = new GiantAugment();
    public static final AugmentType<GiantAugment> TYPE = new AugmentType<>(
        Utils.id("giant"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<GiantAugment> type()
    {
        return TYPE;
    }
}
