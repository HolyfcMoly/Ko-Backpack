// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.challenge;

import com.mojang.serialization.Codec;
import com.backpacked.common.tracker.IProgressTracker;
import com.backpacked.common.tracker.ProgressFormatter;
import net.minecraft.resources.Identifier;

public abstract class Challenge
{
    public static final Codec<Challenge> CODEC = ChallengeSerializer.CODEC.dispatch(Challenge::getSerializer, ChallengeSerializer::codec);

    protected Challenge() {}

    public abstract ChallengeSerializer<?> getSerializer();

    public abstract IProgressTracker createProgressTracker(ProgressFormatter formatter, Identifier backpackId);
}
