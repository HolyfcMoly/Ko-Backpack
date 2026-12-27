// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageResponseShelfKey(int backpackIndex, Augments.Position position, boolean valid) implements CustomPacketPayload
{
    public static final Type<MessageResponseShelfKey> TYPE = new Type<>(Utils.id("response_shelf_key"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageResponseShelfKey> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageResponseShelfKey::backpackIndex,
        Augments.Position.STREAM_CODEC, MessageResponseShelfKey::position,
        ByteBufCodecs.BOOL, MessageResponseShelfKey::valid,
        MessageResponseShelfKey::new
    );

    @Override
    public Type<MessageResponseShelfKey> type()
    {
        return TYPE;
    }
}
