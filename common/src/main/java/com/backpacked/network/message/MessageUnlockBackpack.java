// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record MessageUnlockBackpack(Identifier cosmeticId) implements CustomPacketPayload
{
    public static final Type<MessageUnlockBackpack> TYPE = new Type<>(Utils.id("unlock_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageUnlockBackpack> STREAM_CODEC = StreamCodec.composite(
        Identifier.STREAM_CODEC, MessageUnlockBackpack::cosmeticId,
        MessageUnlockBackpack::new
    );

    @Override
    public Type<MessageUnlockBackpack> type()
    {
        return TYPE;
    }
}
