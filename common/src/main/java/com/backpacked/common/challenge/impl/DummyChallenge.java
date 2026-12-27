// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.challenge.impl;

import com.mojang.serialization.MapCodec;
import com.backpacked.common.challenge.Challenge;
import com.backpacked.common.challenge.ChallengeSerializer;
import com.backpacked.common.tracker.IProgressTracker;
import com.backpacked.common.tracker.ProgressFormatter;
import com.backpacked.util.Utils;
import net.minecraft.resources.Identifier;

public final class DummyChallenge extends Challenge
{
    public static final DummyChallenge INSTANCE = new DummyChallenge();
    public static final MapCodec<DummyChallenge> CODEC = MapCodec.unit(INSTANCE);

    private DummyChallenge()
    {
        super();
    }

    @Override
    public ChallengeSerializer<?> getSerializer()
    {
        return new ChallengeSerializer<>(Utils.id("dummy"), DummyChallenge.CODEC);
    }

    @Override
    public IProgressTracker createProgressTracker(ProgressFormatter formatter, Identifier backpackId)
    {
        return null;
    }
}
