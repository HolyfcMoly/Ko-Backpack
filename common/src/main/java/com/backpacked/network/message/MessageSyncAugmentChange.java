// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageSyncAugmentChange(Augments.Position position, Augment<?> augment) implements CustomPacketPayload
{
    public static final Type<MessageSyncAugmentChange> TYPE = new Type<>(Utils.id("sync_augment_change"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncAugmentChange> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageSyncAugmentChange::position,
        Augment.STREAM_CODEC, MessageSyncAugmentChange::augment,
        MessageSyncAugmentChange::new
    );

    @Override
    public Type<MessageSyncAugmentChange> type()
    {
        return TYPE;
    }
}
