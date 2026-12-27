// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.backpack;

import com.backpacked.core.ModAttachments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.google.common.collect.ImmutableList;
import com.backpacked.Config;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.network.message.MessageSyncBackpacks;
import com.backpacked.network.message.MessageUnlockBackpack;
import com.backpacked.util.Utils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BackpackManager
{
    private static final Identifier FALLBACK_MODEL = Utils.id("vintage");
    private static volatile Identifier defaultCosmetic;
    private static BackpackManager instance;

    public static BackpackManager instance()
    {
        if(instance == null)
        {
            instance = new BackpackManager();
        }
        return instance;
    }

    private Map<Identifier, Backpack> loadedBackpacks = new HashMap<>();

    private BackpackManager() {}

    public void updateBackpacks(Map<Identifier, Backpack> map)
    {
        this.loadedBackpacks = map;
    }

    @Nullable
    public Backpack getBackpack(Identifier id)
    {
        return this.loadedBackpacks.get(id);
    }

    public List<Backpack> getBackpacks()
    {
        return ImmutableList.copyOf(this.loadedBackpacks.values());
    }

    public void unlockBackpack(ServerPlayer player, Identifier id)
    {
        // Prevents unlocking backpacks when all backpacks are forcefully unlocked.
        // This helps in the case a server owner wants to revert the change.
        if(Config.BACKPACK.cosmetics.unlockAllCosmetics.get())
            return;

        if(!this.loadedBackpacks.containsKey(id))
            return;

        UnlockManager.getTracker(player).ifPresent(impl -> {
            if(impl.unlockBackpack(id)) {
                ModAttachments.syncMutated(player, ModAttachments.UNLOCK_TRACKER);
                ServerPlayNetworking.send(player, new MessageUnlockBackpack(id));
            }
        });
    }

    public MessageSyncBackpacks getSyncMessage()
    {
        return new MessageSyncBackpacks(this.getBackpacks());
    }

    public static void updateDefaultCosmetic()
    {
        defaultCosmetic = Identifier.tryParse(Config.BACKPACK.cosmetics.defaultCosmetic.get());
    }

    @Nullable
    public static Identifier getDefaultCosmetic()
    {
        return defaultCosmetic;
    }

    public static Identifier getDefaultOrFallbackCosmetic()
    {
        return defaultCosmetic != null ? defaultCosmetic : FALLBACK_MODEL;
    }
}
