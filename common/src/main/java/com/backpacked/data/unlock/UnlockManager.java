// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.data.unlock;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.core.ModAttachments;
import com.backpacked.network.message.MessageSyncUnlockTracker;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public final class UnlockManager
{
    private static UnlockManager instance;

    public static UnlockManager instance()
    {
        if(instance == null)
        {
            instance = new UnlockManager();
        }
        return instance;
    }

    private final Set<ServerPlayer> testForCompletion = new HashSet<>();

    private UnlockManager()
    {
        ServerPlayerEvents.JOIN.register(this::onPlayerLoggedIn);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> this.syncUnlocks(newPlayer));
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> this.syncUnlocks(player));
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        /*EntityEvents.LIVING_ENTITY_DEATH.register(this::onEntityDeath);
        BackpackedEvents.BRED_ANIMAL.register(this::onBredAnimal);
        PlayerEvents.CRAFT_ITEM.register(this::onCraftedItem);*/
    }

    private void onPlayerLoggedIn(ServerPlayer player)
    {
        getTracker(player).ifPresent(unlockTracker -> {
            ServerPlayNetworking.send(player, new MessageSyncUnlockTracker(unlockTracker.getUnlockedBackpacks()));
            queuePlayerForCompletionTest(player); // Safeguard to complete challenges
        });
    }

    private void syncUnlocks(ServerPlayer player)
    {
        getTracker(player).ifPresent(unlockTracker ->
                ServerPlayNetworking.send(player, new MessageSyncUnlockTracker(unlockTracker.getUnlockedBackpacks())));
    }

    private void onServerTick(MinecraftServer server)
    {
        if(this.testForCompletion.isEmpty())
            return;

        for(ServerPlayer player : this.testForCompletion)
        {
            getTracker(player).ifPresent(unlockTracker ->
            {
                unlockTracker.getProgressTrackerMap().forEach((location, progressTracker) ->
                {
                    if(!unlockTracker.getUnlockedBackpacks().contains(location) && progressTracker.isComplete())
                    {
                        BackpackManager.instance().unlockBackpack(player, location);
                    }
                });
            });
        }
        this.testForCompletion.clear();
    }

    public static void queuePlayerForCompletionTest(ServerPlayer player)
    {
        instance().testForCompletion.add(player);
    }

    public static Optional<UnlockTracker> getTracker(Player player)
    {
        return Optional.ofNullable(player.getAttachedOrCreate(ModAttachments.UNLOCK_TRACKER));
    }

    public static <T> List<T> getIncompleteTrackers(Player player, Class<T> trackerClass)
    {
        UnlockTracker tracker = player.getAttachedOrCreate(ModAttachments.UNLOCK_TRACKER);
        return tracker != null ? tracker.getIncompleteProgressTrackers(trackerClass) : Collections.emptyList();
    }
}
