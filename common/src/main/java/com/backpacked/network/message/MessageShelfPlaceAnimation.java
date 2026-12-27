// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record MessageShelfPlaceAnimation(BlockPos pos) implements CustomPacketPayload
{
    public static final Type<MessageShelfPlaceAnimation> TYPE = new Type<>(Utils.id("shelf_place_animation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageShelfPlaceAnimation> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, MessageShelfPlaceAnimation::pos,
        MessageShelfPlaceAnimation::new
    );

    @Override
    public Type<MessageShelfPlaceAnimation> type()
    {
        return TYPE;
    }
}
