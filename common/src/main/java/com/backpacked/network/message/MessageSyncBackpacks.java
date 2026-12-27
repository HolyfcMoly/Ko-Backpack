// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.backpack.Backpack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record MessageSyncBackpacks(List<Backpack> backpacks) implements CustomPacketPayload
{
    public static final Type<MessageSyncBackpacks> TYPE = new Type<>(Utils.id("sync_backpacks"));

    public static final StreamCodec<FriendlyByteBuf, MessageSyncBackpacks> STREAM_CODEC = StreamCodec.composite(
        Backpack.LIST_STREAM_CODEC, MessageSyncBackpacks::backpacks,
        MessageSyncBackpacks::new
    );

    @Override
    public Type<MessageSyncBackpacks> type()
    {
        return TYPE;
    }
}
