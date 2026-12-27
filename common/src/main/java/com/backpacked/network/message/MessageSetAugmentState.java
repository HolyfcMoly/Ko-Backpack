// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.augment.Augments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageSetAugmentState(Augments.Position position, boolean state) implements CustomPacketPayload
{
    public static final Type<MessageSetAugmentState> TYPE = new Type<>(Utils.id("set_augment_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSetAugmentState> STREAM_CODEC = StreamCodec.composite(
        Augments.Position.STREAM_CODEC, MessageSetAugmentState::position,
        ByteBufCodecs.BOOL, MessageSetAugmentState::state,
        MessageSetAugmentState::new
    );

    @Override
    public Type<MessageSetAugmentState> type()
    {
        return TYPE;
    }
}
