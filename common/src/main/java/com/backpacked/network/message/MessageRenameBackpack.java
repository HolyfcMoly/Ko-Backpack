// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageRenameBackpack(String value) implements CustomPacketPayload
{
    public static final Type<MessageRenameBackpack> TYPE = new Type<>(Utils.id("rename_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageRenameBackpack> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        MessageRenameBackpack::value,
        MessageRenameBackpack::new
    );

    @Override
    public Type<MessageRenameBackpack> type()
    {
        return TYPE;
    }
}
