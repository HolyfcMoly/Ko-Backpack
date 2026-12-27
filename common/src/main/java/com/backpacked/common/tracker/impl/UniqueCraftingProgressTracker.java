// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.tracker.impl;

import com.mojang.serialization.Codec;
import com.backpacked.common.tracker.ProgressFormatter;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.event.BackpackedEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class UniqueCraftingProgressTracker extends CraftingProgressTracker
{
    protected Set<Identifier> craftedItems = ConcurrentHashMap.newKeySet();

    public UniqueCraftingProgressTracker(int totalCount, ProgressFormatter formatter, Predicate<ItemStack> predicate)
    {
        super(totalCount, formatter, predicate);
    }

    @Override
    protected void processCrafted(ItemStack stack, ServerPlayer player)
    {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!this.craftedItems.contains(id) && this.predicate.test(stack))
        {
            this.count++;
            this.craftedItems.add(id);
            this.markForCompletionTest(player);
        }
    }

    @Override
    public void read(ValueInput input)
    {
        super.read(input);
        this.craftedItems.clear();
        input.list("CraftedItems", Codec.STRING).ifPresent(list -> {
            list.forEach(string -> {
                Identifier id = Identifier.tryParse(string);
                if(id != null) this.craftedItems.add(id);
            });
        });
    }

    @Override
    public void write(ValueOutput output)
    {
        super.write(output);
        ValueOutput.TypedOutputList<String> list = output.list("CraftedItems", Codec.STRING);
        this.craftedItems.forEach(location -> list.add(location.toString()));
    }

    public static void registerEvent()
    {
        BackpackedEvents.CRAFTED_ITEM.register((player, stack) -> {
            UnlockManager.getIncompleteTrackers(player, UniqueCraftingProgressTracker.class).forEach(tracker -> {
                tracker.processCrafted(stack, player);
            });
        });
    }
}
