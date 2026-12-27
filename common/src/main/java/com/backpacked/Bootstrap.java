// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked;

import com.backpacked.common.WanderingTraderEvents;
import com.backpacked.common.augment.AugmentHandler;
import com.backpacked.common.challenge.impl.*;
import com.backpacked.common.tracker.impl.CraftingProgressTracker;
import com.backpacked.common.tracker.impl.UniqueCraftingProgressTracker;
import com.backpacked.config.BackpackedConfig;
import com.backpacked.core.ModCommands;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.network.Network;

public class Bootstrap
{
    public static void init()
    {
        Network.init();
        UnlockManager.instance();
        WanderingTraderEvents.init();
        BackpackedConfig.init();
        ModCommands.init();
        AugmentHandler.init();

        // Register progress trackers
        ExploreBiomeChallenge.Tracker.registerEvent();
        FeedAnimalChallenge.Tracker.registerEvent();
        BreedAnimalChallenge.Tracker.registerEvent();
        InteractWithBlockChallenge.Tracker.registerEvent();
        InteractWithEntityChallenge.Tracker.registerEvent();
        TravelDistanceChallenge.Tracker.registerEvent();
        MineBlockChallenge.Tracker.registerEvent();
        CraftItemChallenge.Tracker.registerEvent();
        MerchantTradeChallenge.Tracker.registerEvent();
        CraftingProgressTracker.registerEvent();
        UniqueCraftingProgressTracker.registerEvent();
    }
}
