// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageOpenBackpack(int backpackIndex) implements CustomPacketPayload
{
    public static final Type<MessageOpenBackpack> TYPE = new Type<>(Utils.id("open_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageOpenBackpack> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageOpenBackpack::backpackIndex,
        MessageOpenBackpack::new
    );

    public MessageOpenBackpack()
    {
        this(-1);
    }

    @Override
    public Type<MessageOpenBackpack> type()
    {
        return TYPE;
    }
}
