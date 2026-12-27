// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.data.pickpocket;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.core.ModAttachments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class TraderPickpocketing
{
    public static final Codec<TraderPickpocketing> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.BOOL.fieldOf("Initialized").forGetter(o -> o.initialized),
        Codec.BOOL.fieldOf("EquippedBackpack").forGetter(o -> o.backpack),
        Codec.BOOL.fieldOf("SpawnedLoot").forGetter(o -> o.spawnedLoot)
    ).apply(instance, TraderPickpocketing::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TraderPickpocketing> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        TraderPickpocketing::isInitialized,
        ByteBufCodecs.BOOL,
        TraderPickpocketing::isBackpackEquipped,
        ByteBufCodecs.BOOL,
        TraderPickpocketing::isLootSpawned,
        TraderPickpocketing::new
    );
    private boolean initialized = false;
    private boolean backpack = false;
    private boolean spawnedLoot = false;
    private final Map<Player, Long> detectedPlayers = new HashMap<>();
    private final Map<UUID, Long> dislikedPlayers = new HashMap<>();

    public TraderPickpocketing() {}

    public TraderPickpocketing(boolean initialized, boolean backpack, boolean spawnedLoot)
    {
        this.initialized = initialized;
        this.backpack = backpack;
        this.spawnedLoot = spawnedLoot;
    }

    public boolean isInitialized()
    {
        return this.initialized;
    }

    public void setInitialized()
    {
        this.initialized = true;
    }

    public void setBackpackEquipped(boolean equipped)
    {
        this.backpack = equipped;
    }

    public boolean isBackpackEquipped()
    {
        return this.backpack;
    }

    public boolean isLootSpawned()
    {
        return this.spawnedLoot;
    }

    public void setLootSpawned()
    {
        this.spawnedLoot = true;
    }

    public Map<Player, Long> getDetectedPlayers()
    {
        return this.detectedPlayers;
    }

    public boolean isDislikedPlayer(Player player)
    {
        return this.dislikedPlayers.containsKey(player.getUUID());
    }

    public void addDislikedPlayer(Player player, long time)
    {
        this.dislikedPlayers.put(player.getUUID(), time);
    }

    public Map<UUID, Long> getDislikedPlayers()
    {
        return this.dislikedPlayers;
    }

    public static Optional<TraderPickpocketing> get(Entity entity)
    {
        if(entity instanceof WanderingTrader trader)
        {
            return Optional.ofNullable(trader.getAttachedOrCreate(ModAttachments.TRADER_PICKPOCKETING));
        }
        return Optional.empty();
    }
}
