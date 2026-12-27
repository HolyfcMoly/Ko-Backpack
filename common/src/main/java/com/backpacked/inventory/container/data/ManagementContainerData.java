// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory.container.data;

import com.backpacked.common.backpack.UnlockableSlots;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ManagementContainerData(UnlockableSlots slots, boolean showInventoryButton)
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ManagementContainerData> STREAM_CODEC = StreamCodec.composite(
        UnlockableSlots.STREAM_CODEC, ManagementContainerData::slots,
        ByteBufCodecs.BOOL, ManagementContainerData::showInventoryButton,
        ManagementContainerData::new
    );
}
