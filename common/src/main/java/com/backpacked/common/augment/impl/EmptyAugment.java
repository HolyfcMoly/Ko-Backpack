// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless empty augment. Both codecs resolve to the shared instance. */
public record EmptyAugment() implements Augment<EmptyAugment>
{
    public static final EmptyAugment INSTANCE = new EmptyAugment();
    public static final AugmentType<EmptyAugment> TYPE = new AugmentType<>(
        Utils.id("empty"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<EmptyAugment> type()
    {
        return TYPE;
    }
}
