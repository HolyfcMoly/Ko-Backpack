// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.inventory.container;

import com.backpacked.Config;
import com.backpacked.common.Pagination;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.core.ModAttachments;
import com.backpacked.util.PickpocketUtil;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class WanderingTraderContainer extends BackpackContainerMenu
{
    private final WanderingTrader trader;

    public WanderingTraderContainer(int id, Inventory playerInventory, WanderingTrader trader)
    {
        super(id, playerInventory, trader.getInventory(), trader.getId(), 0, 8, 1, false, UnlockableSlots.ALL, Pagination.NONE, Augments.EMPTY, UnlockableSlots.NONE);
        this.trader = trader;
    }

    @Override
    public boolean stillValid(Player playerIn)
    {
        return this.trader.isAlive() && Optional.ofNullable(this.trader.getAttachedOrCreate(ModAttachments.TRADER_PICKPOCKETING)).map(data -> !data.getDetectedPlayers().containsKey(playerIn)).orElse(false) && PickpocketUtil.canPickpocketEntity(this.trader, playerIn, Config.PICKPOCKETING.maxReachDistance.get() + 0.5);
    }
}
