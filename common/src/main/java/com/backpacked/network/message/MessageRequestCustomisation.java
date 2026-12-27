// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageRequestCustomisation(int backpackIndex) implements CustomPacketPayload
{
    public static final Type<MessageRequestCustomisation> TYPE = new Type<>(Utils.id("request_customisation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageRequestCustomisation> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            MessageRequestCustomisation::backpackIndex,
            MessageRequestCustomisation::new
    );

    @Override
    public Type<MessageRequestCustomisation> type()
    {
        return TYPE;
    }
}
