// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.ItemSorting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageSortBackpack(ItemSorting sorting) implements CustomPacketPayload
{
    public static final Type<MessageSortBackpack> TYPE = new Type<>(Utils.id("sort_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSortBackpack> STREAM_CODEC = StreamCodec.composite(
        ItemSorting.STREAM_CODEC, MessageSortBackpack::sorting,
        MessageSortBackpack::new
    );

    @Override
    public Type<MessageSortBackpack> type()
    {
        return TYPE;
    }
}
