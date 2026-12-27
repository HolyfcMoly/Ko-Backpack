// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.backpacked.common.backpack.CosmeticProperties;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public record MessageOpenCustomisation(int backpackIndex, Map<Identifier, Component> progressMap, CosmeticProperties properties,
                                       boolean showCosmeticWarning, Map<Identifier, Double> completionProgressMap) implements CustomPacketPayload
{
    public static final Type<MessageOpenCustomisation> TYPE = new Type<>(Utils.id("open_customisation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageOpenCustomisation> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, MessageOpenCustomisation::backpackIndex,
        ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ComponentSerialization.STREAM_CODEC), MessageOpenCustomisation::progressMap,
        CosmeticProperties.STREAM_CODEC, MessageOpenCustomisation::properties,
        ByteBufCodecs.BOOL, MessageOpenCustomisation::showCosmeticWarning,
        ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.DOUBLE), MessageOpenCustomisation::completionProgressMap,
        MessageOpenCustomisation::new
    );

    @Override
    public Type<MessageOpenCustomisation> type()
    {
        return TYPE;
    }
}
