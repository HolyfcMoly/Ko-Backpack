// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.tracker.impl;

import com.backpacked.common.tracker.IProgressTracker;
import com.backpacked.common.tracker.ProgressFormatter;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.event.BackpackedEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.function.Predicate;


public class CraftingProgressTracker implements IProgressTracker
{
    protected int count;
    protected final int totalCount;
    private final ProgressFormatter formatter;
    protected final Predicate<ItemStack> predicate;

    public CraftingProgressTracker(int totalCount, ProgressFormatter formatter, Predicate<ItemStack> predicate)
    {
        this.totalCount = totalCount;
        this.formatter = formatter;
        this.predicate = predicate;
    }

    protected void processCrafted(ItemStack stack, ServerPlayer player)
    {
        if(this.predicate.test(stack))
        {
            this.count += stack.getCount();
            this.markForCompletionTest(player);
        }
    }

    @Override
    public boolean isComplete()
    {
        return this.count >= this.totalCount;
    }

    @Override
    public void read(ValueInput input)
    {
        this.count = input.getIntOr("Count", 0);
    }

    @Override
    public void write(ValueOutput output)
    {
        output.putInt("Count", this.count);
    }

    @Override
    public Component getDisplayComponent()
    {
        return this.formatter.formatter().apply(this.count, this.totalCount);
    }

    @Override
    public double getCompletionProgress()
    {
        return Mth.clamp(this.count / (double) Math.max(1, this.totalCount), 0, 1);
    }

    public static void registerEvent()
    {
        BackpackedEvents.CRAFTED_ITEM.register((player, stack) -> {
            UnlockManager.getIncompleteTrackers(player, CraftingProgressTracker.class).forEach(tracker -> {
                tracker.processCrafted(stack, player);
            });
        });
    }
}
