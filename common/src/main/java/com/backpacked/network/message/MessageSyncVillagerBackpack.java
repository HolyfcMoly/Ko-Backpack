// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MessageSyncVillagerBackpack(int entityId) implements CustomPacketPayload
{
    public static final Type<MessageSyncVillagerBackpack> TYPE = new Type<>(Utils.id("sync_villager_backpack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncVillagerBackpack> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageSyncVillagerBackpack::entityId,
        MessageSyncVillagerBackpack::new
    );

    @Override
    public Type<MessageSyncVillagerBackpack> type()
    {
        return TYPE;
    }
}
