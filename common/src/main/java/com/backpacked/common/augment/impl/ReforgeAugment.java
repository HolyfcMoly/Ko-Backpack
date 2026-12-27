// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless reforge augment. Both codecs resolve to the shared instance. */
public class ReforgeAugment implements Augment<ReforgeAugment>
{
    public static final ReforgeAugment INSTANCE = new ReforgeAugment();
    public static final AugmentType<ReforgeAugment> TYPE = new AugmentType<>(
        Utils.id("reforge"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<ReforgeAugment> type()
    {
        return TYPE;
    }
}
