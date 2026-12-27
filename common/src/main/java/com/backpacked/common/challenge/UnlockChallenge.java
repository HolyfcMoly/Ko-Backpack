// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.challenge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.backpacked.common.challenge.impl.DummyChallenge;
import com.backpacked.common.tracker.ProgressFormatter;

public record UnlockChallenge(ProgressFormatter formatter, Challenge challenge)
{
    public static final Codec<UnlockChallenge> CODEC = RecordCodecBuilder.create(builder -> builder.group(
        ProgressFormatter.CODEC.fieldOf("formatter").orElse(ProgressFormatter.INCOMPLETE_COMPLETE).forGetter(unlockChallenge -> unlockChallenge.formatter),
        Challenge.CODEC.fieldOf("challenge").forGetter(unlockChallenge -> unlockChallenge.challenge)
    ).apply(builder, UnlockChallenge::new));
    public static final UnlockChallenge DUMMY = new UnlockChallenge(ProgressFormatter.INCOMPLETE_COMPLETE, DummyChallenge.INSTANCE);
}
