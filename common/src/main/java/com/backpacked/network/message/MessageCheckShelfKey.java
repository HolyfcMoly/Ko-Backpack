// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageCheckShelfKey(int backpackIndex, Augments.Position position) implements CustomPacketPayload
{
    public static final Type<MessageCheckShelfKey> TYPE = new Type<>(Utils.id("check_shelf_key"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageCheckShelfKey> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageCheckShelfKey::backpackIndex,
        Augments.Position.STREAM_CODEC, MessageCheckShelfKey::position,
        MessageCheckShelfKey::new
    );

    @Override
    public Type<MessageCheckShelfKey> type()
    {
        return TYPE;
    }
}
