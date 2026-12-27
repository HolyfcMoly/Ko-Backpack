// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.Navigate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageNavigateBackpack(Navigate navigate) implements CustomPacketPayload
{
    public static final Type<MessageNavigateBackpack> TYPE = new Type<>(Utils.id("navigate_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageNavigateBackpack> STREAM_CODEC = StreamCodec.composite(
         Navigate.STREAM_CODEC, MessageNavigateBackpack::navigate,
         MessageNavigateBackpack::new
    );

    @Override
    public Type<MessageNavigateBackpack> type()
    {
        return TYPE;
    }
}
