// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform.services;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import com.backpacked.blockentity.ShelfBlockEntity;
import com.backpacked.common.Pagination;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.item.BackpackItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public interface IBackpackHelper
{
    boolean isBackpackVisible(Player player);

    ShelfBlockEntity createShelfBlockEntityType(BlockPos pos, BlockState state);

    void openBackpackScreen(ServerPlayer openingPlayer, Container inventory, int ownerId, int backpackIndex, int cols, int rows, boolean owner, UnlockableSlots slots, Pagination pagination, Augments augments, Component title, UnlockableSlots bays, Optional<Identifier> frame);

    BackpackItem createBackpackItem(Item.Properties properties);
}
