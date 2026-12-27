// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageSyncUnlockAugmentBay(Augments.Position position) implements CustomPacketPayload
{
    public static final Type<MessageSyncUnlockAugmentBay> TYPE = new Type<>(Utils.id("sync_unlock_augment_bay"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncUnlockAugmentBay> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageSyncUnlockAugmentBay::position,
        MessageSyncUnlockAugmentBay::new
    );

    @Override
    public Type<MessageSyncUnlockAugmentBay> type()
    {
        return TYPE;
    }
}
