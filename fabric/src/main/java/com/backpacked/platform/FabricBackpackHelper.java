// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.platform;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import com.backpacked.blockentity.ShelfBlockEntity;
import com.backpacked.common.Pagination;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.core.ModContainers;
import com.backpacked.inventory.container.BackpackContainerMenu;
import com.backpacked.inventory.container.data.BackpackContainerData;
import com.backpacked.item.BackpackItem;
import com.backpacked.platform.services.IBackpackHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public class FabricBackpackHelper implements IBackpackHelper
{
    @Override
    public boolean isBackpackVisible(Player player)
    {
        return true;
    }

    @Override
    public ShelfBlockEntity createShelfBlockEntityType(BlockPos pos, BlockState state)
    {
        return new ShelfBlockEntity(pos, state);
    }

    @Override
    public void openBackpackScreen(ServerPlayer openingPlayer, Container inventory, int ownerId, int backpackIndex, int cols, int rows, boolean owner, UnlockableSlots slots, Pagination pagination, Augments augments, Component title, UnlockableSlots bays, Optional<Identifier> frame)
    {
        ModContainers.open(openingPlayer, title, new BackpackContainerData(backpackIndex, cols, rows, owner, slots, pagination, augments, bays, frame), (id, playerInventory, entity) -> {
            return new BackpackContainerMenu(id, openingPlayer.getInventory(), inventory, ownerId, backpackIndex, cols, rows, owner, slots, pagination, augments, bays);
        });
    }

    @Override
    public BackpackItem createBackpackItem(Item.Properties properties)
    {
        return new BackpackItem(properties);
    }
}
