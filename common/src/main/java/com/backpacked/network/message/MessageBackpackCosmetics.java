// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.backpack.CosmeticProperties;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageBackpackCosmetics(int backpackIndex, CosmeticProperties properties) implements CustomPacketPayload
{
    public static final Type<MessageBackpackCosmetics> TYPE = new Type<>(Utils.id("backpack_cosmetics"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageBackpackCosmetics> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageBackpackCosmetics::backpackIndex,
        CosmeticProperties.STREAM_CODEC, MessageBackpackCosmetics::properties,
        MessageBackpackCosmetics::new
    );

    @Override
    public Type<MessageBackpackCosmetics> type()
    {
        return TYPE;
    }
}
