// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.challenge.impl;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.common.challenge.Challenge;
import com.backpacked.common.challenge.ChallengeSerializer;
import com.backpacked.common.predicates.CraftedItemPredicate;
import com.backpacked.common.tracker.IProgressTracker;
import com.backpacked.common.tracker.ProgressFormatter;
import com.backpacked.common.tracker.impl.CountProgressTracker;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.util.Utils;
import com.backpacked.event.BackpackedEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class CraftItemChallenge extends Challenge
{
    public static final ChallengeSerializer<CraftItemChallenge> SERIALIZER = new ChallengeSerializer<>(
        Utils.id("craft_item"),
        RecordCodecBuilder.mapCodec(builder -> {
            return builder.group(CraftedItemPredicate.CODEC.optionalFieldOf("crafted_item").forGetter(challenge -> {
                return challenge.predicate;
            }), ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(challenge -> {
                return challenge.count;
            })).apply(builder, CraftItemChallenge::new);
        })
    );

    private final Optional<CraftedItemPredicate> predicate;
    private final int count;

    public CraftItemChallenge(Optional<CraftedItemPredicate> predicate, int count)
    {
        super();
        this.predicate = predicate;
        this.count = count;
    }

    @Override
    public ChallengeSerializer<?> getSerializer()
    {
        return SERIALIZER;
    }

    @Override
    public IProgressTracker createProgressTracker(ProgressFormatter formatter, Identifier backpackId)
    {
        return new Tracker(formatter, this.predicate, this.count);
    }

    public static class Tracker extends CountProgressTracker
    {
        private final Optional<CraftedItemPredicate> predicate;

        public Tracker(ProgressFormatter formatter, Optional<CraftedItemPredicate> predicate, int maxCount)
        {
            super(maxCount, formatter);
            this.predicate = predicate;
        }

        public static void registerEvent()
        {
            BackpackedEvents.CRAFTED_ITEM.register((player, stack) -> {
                UnlockManager.getIncompleteTrackers(player, Tracker.class).forEach(tracker -> {
                    if(tracker.predicate.map(p -> p.test(stack)).orElse(true)) {
                        tracker.increment(stack.getCount(), player);
                    }
                });
            });
        }
    }

}
