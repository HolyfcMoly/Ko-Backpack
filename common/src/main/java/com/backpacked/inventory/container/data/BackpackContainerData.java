// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory.container.data;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import io.netty.buffer.ByteBuf;
import com.backpacked.common.Pagination;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.backpack.UnlockableSlots;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BackpackContainerData(int backpackIndex, int columns, int rows, boolean owner, UnlockableSlots slots, Pagination pagination, Augments augments, UnlockableSlots bays, Optional<Identifier> frame)
{
    private static final StreamCodec<ByteBuf, Optional<Identifier>> FRAME_CODEC = Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional);

    public static final StreamCodec<RegistryFriendlyByteBuf, BackpackContainerData> STREAM_CODEC = StreamCodec.of((buf, data) -> {
        ByteBufCodecs.INT.encode(buf, data.backpackIndex);
        ByteBufCodecs.INT.encode(buf, data.columns);
        ByteBufCodecs.INT.encode(buf, data.rows);
        ByteBufCodecs.BOOL.encode(buf, data.owner);
        UnlockableSlots.STREAM_CODEC.encode(buf, data.slots);
        Pagination.STREAM_CODEC.encode(buf, data.pagination);
        Augments.STREAM_CODEC.encode(buf, data.augments);
        UnlockableSlots.STREAM_CODEC.encode(buf, data.bays);
        FRAME_CODEC.encode(buf, data.frame);
    }, buf -> {
        int backpackIndex = buf.readInt();
        int columns = buf.readInt();
        int rows = buf.readInt();
        boolean owner = buf.readBoolean();
        UnlockableSlots slots = UnlockableSlots.STREAM_CODEC.decode(buf);
        Pagination pagination = Pagination.STREAM_CODEC.decode(buf);
        Augments augments = Augments.STREAM_CODEC.decode(buf);
        UnlockableSlots bays = UnlockableSlots.STREAM_CODEC.decode(buf);
        Optional<Identifier> frame = FRAME_CODEC.decode(buf);
        return new BackpackContainerData(backpackIndex, columns, rows, owner, slots, pagination, augments, bays, frame);
    });
}
