// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.augment;

import com.mojang.serialization.Codec;
import com.backpacked.core.ModRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings("unchecked")
public interface Augment<T extends Augment<T>>
{
    Codec<Augment<?>> CODEC = AugmentType.CODEC.dispatch(Augment::type, AugmentType::codec);
    StreamCodec<RegistryFriendlyByteBuf, Augment<?>> STREAM_CODEC = StreamCodec.of((packetBuffer, augment) -> {
        Identifier.STREAM_CODEC.encode(packetBuffer, augment.type().id());
        ((StreamCodec<RegistryFriendlyByteBuf, Augment<?>>) augment.type().streamCodec()).encode(packetBuffer, augment);
    }, packetBuffer -> {
        Identifier id = packetBuffer.readIdentifier();
        AugmentType<?> type = ModRegistries.AUGMENT_TYPES.getValue(id);
        if(type == null)
            throw new IllegalStateException("Unknown augment type " + id);
        return type.streamCodec().decode(packetBuffer);
    });

    AugmentType<T> type();

    default T onUpdate(ServerPlayer player, Augment<?> current)
    {
        return (T) this;
    }
}
