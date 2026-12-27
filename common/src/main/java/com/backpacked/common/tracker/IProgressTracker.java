// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.tracker;

import com.backpacked.data.unlock.UnlockManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface IProgressTracker
{
    boolean isComplete();

    void read(ValueInput input);

    void write(ValueOutput output);

    Component getDisplayComponent();

    double getCompletionProgress();

    default void markForCompletionTest(ServerPlayer player)
    {
        UnlockManager.queuePlayerForCompletionTest(player);
    }
}
