// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

public record MessageSyncUnlockTracker(Set<Identifier> unlockedBackpacks) implements CustomPacketPayload
{
    public static final Type<MessageSyncUnlockTracker> TYPE = new Type<>(Utils.id("sync_unlock_tracker"));

    public static final StreamCodec<ByteBuf, Set<Identifier>> RESOURCE_LOCATION_SET_STREAM_CODEC = Identifier.STREAM_CODEC.apply(
        ByteBufCodecs.collection(HashSet::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncUnlockTracker> STREAM_CODEC = StreamCodec.composite(
        RESOURCE_LOCATION_SET_STREAM_CODEC, MessageSyncUnlockTracker::unlockedBackpacks,
        MessageSyncUnlockTracker::new
    );

    public MessageSyncUnlockTracker
    {
        unlockedBackpacks = Set.copyOf(unlockedBackpacks); // Encoded later on the network thread
    }

    @Override
    public Type<MessageSyncUnlockTracker> type()
    {
        return TYPE;
    }
}
