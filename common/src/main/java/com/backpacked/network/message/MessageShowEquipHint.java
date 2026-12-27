// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageShowEquipHint() implements CustomPacketPayload
{
    public static final Type<MessageShowEquipHint> TYPE = new Type<>(Utils.id("show_equip_hint"));

    public static final MessageShowEquipHint INSTANCE = new MessageShowEquipHint();
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageShowEquipHint> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<MessageShowEquipHint> type()
    {
        return TYPE;
    }
}
