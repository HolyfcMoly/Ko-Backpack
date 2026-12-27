// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augment;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record MessageChangeAugment(Augments.Position position, Identifier augmentTypeId) implements CustomPacketPayload
{
    public static final Type<MessageChangeAugment> TYPE = new Type<>(Utils.id("change_augment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageChangeAugment> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageChangeAugment::position,
        Identifier.STREAM_CODEC, MessageChangeAugment::augmentTypeId,
        MessageChangeAugment::new
    );

    public MessageChangeAugment(Augments.Position position, Augment<?> augment)
    {
        this(position, augment.type().id());
    }

    @Override
    public Type<MessageChangeAugment> type()
    {
        return TYPE;
    }
}
