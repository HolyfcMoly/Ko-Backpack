// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.backpack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.Config;
import com.backpacked.common.challenge.UnlockChallenge;
import com.backpacked.common.tracker.IProgressTracker;
import com.backpacked.data.unlock.UnlockManager;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class Backpack
{
    /** Frames of the backpack menu are unlocked like backpacks, and are told apart by their name */
    public static final String FRAME_PREFIX = "frame_";

    public static final StreamCodec<FriendlyByteBuf, Backpack> STREAM_CODEC = StreamCodec.of((buf, backpack) -> {
        backpack.checkSetup();
        buf.writeIdentifier(backpack.id);
        buf.writeBoolean(backpack.unlockChallenge.isPresent());
        buf.writeBoolean(backpack.error);
    }, Backpack::new);
    public static final StreamCodec<FriendlyByteBuf, List<Backpack>> LIST_STREAM_CODEC = STREAM_CODEC.apply(
        ByteBufCodecs.collection(NonNullList::createWithCapacity)
    );
    public static final Codec<Backpack> CODEC = RecordCodecBuilder.create(builder -> {
        return builder.group(UnlockChallenge.CODEC.optionalFieldOf("unlock_challenge").forGetter(backpack -> {
            return backpack.unlockChallenge;
        })).apply(builder, Backpack::new);
    });

    private final Optional<UnlockChallenge> unlockChallenge;
    private Identifier id;
    private String translationKey;
    private boolean setup = false;
    private boolean error = false;

    public Backpack(Optional<UnlockChallenge> unlockChallenge)
    {
        this.unlockChallenge = unlockChallenge;
    }

    public Backpack(FriendlyByteBuf buf)
    {
        Identifier id = buf.readIdentifier();
        this.setup(id);
        this.unlockChallenge = buf.readBoolean() ? Optional.of(UnlockChallenge.DUMMY) : Optional.empty();
        this.error = buf.readBoolean();
    }

    public Optional<UnlockChallenge> getUnlockChallenge()
    {
        return this.unlockChallenge;
    }

    public Identifier getId()
    {
        this.checkSetup();
        return this.id;
    }

    public boolean isFrame()
    {
        return this.getId().getPath().startsWith(FRAME_PREFIX);
    }

    public String getTranslationKey()
    {
        return this.translationKey;
    }

    public boolean isUnlocked(Player player)
    {
        return UnlockManager.getTracker(player).map(tracker -> tracker.isUnlocked(this.id)).orElse(false) || this.unlockChallenge.isEmpty() || Config.BACKPACK.cosmetics.unlockAllCosmetics.get();
    }

    @Nullable
    public IProgressTracker createProgressTracker(Identifier backpackId)
    {
        return this.unlockChallenge.map(c -> c.challenge().createProgressTracker(c.formatter(), backpackId)).orElse(null);
    }

    public void setup(Identifier id)
    {
        if(!this.setup)
        {
            this.id = id;
            this.translationKey = "backpack.%s.%s".formatted(id.getNamespace(), id.getPath());
            this.setup = true;
        }
    }

    protected void checkSetup()
    {
        if(!this.setup)
        {
            throw new RuntimeException("Backpack is not setup");
        }
    }

    public void markErrored()
    {
        this.error = true;
    }

    public boolean isErrored()
    {
        return this.error;
    }
}
