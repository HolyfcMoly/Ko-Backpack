// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageRequestManagement() implements CustomPacketPayload
{
    public static final Type<MessageRequestManagement> TYPE = new Type<>(Utils.id("request_management"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageRequestManagement> STREAM_CODEC = StreamCodec.unit(new MessageRequestManagement());

    @Override
    public Type<MessageRequestManagement> type()
    {
        return TYPE;
    }
}
