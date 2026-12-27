// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event;

import com.backpacked.event.block.InteractedWithBlock;
import com.backpacked.event.block.MinedBlock;
import com.backpacked.event.entity.*;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class BackpackedEvents
{
    public static final Event<FeedAnimal> FEED_ANIMAL = EventFactory.createArrayBacked(FeedAnimal.class, listeners -> (animal, player) -> {
        for(var listener : listeners) {
            listener.handle(animal, player);
        }
    });

    public static final Event<BredAnimal> BRED_ANIMAL = EventFactory.createArrayBacked(BredAnimal.class, listeners -> (first, second, player) -> {
        for(var listener : listeners) {
            listener.handle(first, second, player);
        }
    });

    public static final Event<MinedBlock.CaptureTag> MINED_BLOCK_CAPTURE_TAG = EventFactory.createArrayBacked(MinedBlock.CaptureTag.class, listeners -> player -> {
        for(var listener : listeners) {
            if(listener.handle(player)) {
                return true;
            }
        }
        return false;
    });

    public static final Event<MinedBlock> MINED_BLOCK = EventFactory.createArrayBacked(MinedBlock.class, listeners -> (snapshot, stack, player) -> {
        for(var listener : listeners) {
            listener.handle(snapshot, stack, player);
        }
    });

    public static final Event<ExploreUpdate> EXPLORE_UPDATE = EventFactory.createArrayBacked(ExploreUpdate.class, listeners -> (key, player) -> {
        for(var listener : listeners) {
            listener.handle(key, player);
        }
    });

    public static final Event<InteractedWithBlock.CaptureTag> INTERACTED_WITH_BLOCK_CAPTURE_TAG = EventFactory.createArrayBacked(InteractedWithBlock.CaptureTag.class, listeners -> (state, stack, player) -> {
        for(var listener : listeners) {
            if(listener.handle(state, stack, player)) {
                return true;
            }
        }
        return false;
    });

    public static final Event<InteractedWithBlock> INTERACTED_WITH_BLOCK = EventFactory.createArrayBacked(InteractedWithBlock.class, listeners -> (state, stack, tag, player) -> {
        for(var listener : listeners) {
            listener.handle(state, stack, tag, player);
        }
    });

    public static final Event<InteractedWithEntity.Capture> INTERACTED_WITH_ENTITY_CAPTURE = EventFactory.createArrayBacked(InteractedWithEntity.Capture.class, listeners -> (player, stack, entity, consumer) -> {
        for(var listener : listeners) {
            listener.handle(player, stack, entity, consumer);
        }
    });

    public static final Event<InteractedWithEntity> INTERACTED_WITH_ENTITY = EventFactory.createArrayBacked(InteractedWithEntity.class, listeners -> (player, stack, entity, capturedIds) -> {
        for(var listener : listeners) {
            listener.handle(player, stack, entity, capturedIds);
        }
    });

    public static final Event<PlayerTravel> PLAYER_TRAVEL = EventFactory.createArrayBacked(PlayerTravel.class, listeners -> (player, distance, style) -> {
        for(var listener : listeners) {
            listener.handle(player, distance, style);
        }
    });

    public static final Event<MerchantTrade> MERCHANT_TRADE = EventFactory.createArrayBacked(MerchantTrade.class, listeners -> (merchant, player, stack) -> {
        for(var listener : listeners) {
            listener.handle(merchant, player, stack);
        }
    });

    public static final Event<CraftedItem> CRAFTED_ITEM = EventFactory.createArrayBacked(CraftedItem.class, listeners -> (player, stack) -> {
        for(var listener : listeners) {
            listener.handle(player, stack);
        }
    });

    @FunctionalInterface
    public interface CraftedItem
    {
        void handle(ServerPlayer player, ItemStack stack);
    }
}
