// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record MessageSyncUnlockSlot(List<Integer> unlockedSlotIndexes) implements CustomPacketPayload
{
    public static final Type<MessageSyncUnlockSlot> TYPE = new Type<>(Utils.id("sync_unlock_slot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncUnlockSlot> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.UNSIGNED_SHORT.apply(ByteBufCodecs.list()), MessageSyncUnlockSlot::unlockedSlotIndexes,
        MessageSyncUnlockSlot::new
    );

    @Override
    public Type<MessageSyncUnlockSlot> type()
    {
        return TYPE;
    }
}
