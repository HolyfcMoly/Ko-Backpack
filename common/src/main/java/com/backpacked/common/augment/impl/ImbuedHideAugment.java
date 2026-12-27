// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/** Stateless imbued hide augment. Both codecs resolve to the shared instance. */
public class ImbuedHideAugment implements Augment<ImbuedHideAugment>
{
    public static final ImbuedHideAugment INSTANCE = new ImbuedHideAugment();
    public static final AugmentType<ImbuedHideAugment> TYPE = new AugmentType<>(
            Utils.id("imbued_hide"),
            MapCodec.unit(INSTANCE),
            StreamCodec.unit(INSTANCE),
            () -> INSTANCE
    );

    @Override
    public AugmentType<ImbuedHideAugment> type()
    {
        return TYPE;
    }
}
