// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.event.block;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface InteractedWithBlock
{
    void handle(BlockState original, ItemStack stack, @Nullable CompoundTag tag, ServerPlayer player);

    @FunctionalInterface
    interface CaptureTag
    {
        boolean handle(BlockState original, ItemStack stack, ServerPlayer player);
    }
}
