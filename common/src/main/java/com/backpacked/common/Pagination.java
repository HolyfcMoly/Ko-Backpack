// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.backpacked.network.message.MessageNavigateBackpack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Pagination(int currentPage, int totalPages)
{
    public static final Pagination NONE = new Pagination(0, 0);

    public static final StreamCodec<RegistryFriendlyByteBuf, Pagination> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, Pagination::currentPage,
        ByteBufCodecs.INT, Pagination::totalPages,
        Pagination::new
    );

    public void nextPage()
    {
        ClientPlayNetworking.send(new MessageNavigateBackpack(Navigate.NEXT));
    }

    public void previousPage()
    {
        ClientPlayNetworking.send(new MessageNavigateBackpack(Navigate.PREVIOUS));
    }
}
