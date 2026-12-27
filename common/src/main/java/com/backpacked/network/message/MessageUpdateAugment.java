// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageUpdateAugment(Augments.Position position, Augment<?> augment) implements CustomPacketPayload
{
    public static final Type<MessageUpdateAugment> TYPE = new Type<>(Utils.id("update_augment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageUpdateAugment> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageUpdateAugment::position,
        Augment.STREAM_CODEC, MessageUpdateAugment::augment,
        MessageUpdateAugment::new
    );

    @Override
    public Type<MessageUpdateAugment> type()
    {
        return TYPE;
    }
}
