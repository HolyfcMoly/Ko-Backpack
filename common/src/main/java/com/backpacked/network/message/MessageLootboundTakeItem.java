// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network.message;

import com.backpacked.util.Utils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public record MessageLootboundTakeItem(int entityId, ItemStack stack, Vec3 pos, boolean sound) implements CustomPacketPayload
{
    public static final Type<MessageLootboundTakeItem> TYPE = new Type<>(Utils.id("lootbound_take_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageLootboundTakeItem> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MessageLootboundTakeItem::entityId,
        ItemStack.STREAM_CODEC, MessageLootboundTakeItem::stack,
        ByteBufCodecs.fromCodec(Vec3.CODEC), MessageLootboundTakeItem::pos,
        ByteBufCodecs.BOOL, MessageLootboundTakeItem::sound,
        MessageLootboundTakeItem::new
    );

    @Override
    public Type<MessageLootboundTakeItem> type()
    {
        return TYPE;
    }
}
