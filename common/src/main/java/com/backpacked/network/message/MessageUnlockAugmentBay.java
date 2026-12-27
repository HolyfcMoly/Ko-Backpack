// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageUnlockAugmentBay(Augments.Position position) implements CustomPacketPayload
{
    public static final Type<MessageUnlockAugmentBay> TYPE = new Type<>(Utils.id("unlock_augment_bat"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageUnlockAugmentBay> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageUnlockAugmentBay::position,
        MessageUnlockAugmentBay::new
    );

    @Override
    public Type<MessageUnlockAugmentBay> type()
    {
        return TYPE;
    }
}
