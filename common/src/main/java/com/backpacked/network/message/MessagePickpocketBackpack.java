// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessagePickpocketBackpack(int entityId) implements CustomPacketPayload
{
    public static final Type<MessagePickpocketBackpack> TYPE = new Type<>(Utils.id("pickpocket_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessagePickpocketBackpack> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessagePickpocketBackpack::entityId,
        MessagePickpocketBackpack::new
    );

    @Override
    public Type<MessagePickpocketBackpack> type()
    {
        return TYPE;
    }
}
