// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record MessageUnlockSlot(List<Integer> slotIndexes) implements CustomPacketPayload
{
    public static final Type<MessageUnlockSlot> TYPE = new Type<>(Utils.id("unlock_slot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageUnlockSlot> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.UNSIGNED_SHORT.apply(ByteBufCodecs.list(255)), MessageUnlockSlot::slotIndexes,
        MessageUnlockSlot::new
    );

    @Override
    public Type<MessageUnlockSlot> type()
    {
        return TYPE;
    }
}
