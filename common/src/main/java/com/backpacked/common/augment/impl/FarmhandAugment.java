// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless farmhand augment. Both codecs resolve to the shared instance. */
public final class FarmhandAugment implements Augment<FarmhandAugment>
{
    public static final FarmhandAugment INSTANCE = new FarmhandAugment();
    public static final AugmentType<FarmhandAugment> TYPE = new AugmentType<>(
        Utils.id("farmhand"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<FarmhandAugment> type()
    {
        return TYPE;
    }
}
