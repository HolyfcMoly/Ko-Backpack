// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record MessageFarmhandPlant(ItemStack stack, int entityId, BlockPos pos) implements CustomPacketPayload
{
    public static final Type<MessageFarmhandPlant> TYPE = new Type<>(Utils.id("farmhand_plant"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageFarmhandPlant> STREAM_CODEC = StreamCodec.composite(
        ItemStack.OPTIONAL_STREAM_CODEC, MessageFarmhandPlant::stack,
        ByteBufCodecs.INT, MessageFarmhandPlant::entityId,
        BlockPos.STREAM_CODEC, MessageFarmhandPlant::pos,
        MessageFarmhandPlant::new
    );

    @Override
    public Type<MessageFarmhandPlant> type()
    {
        return TYPE;
    }
}
