// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.backpacked.common.augment.AugmentHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Mixin(Block.class)
public class BlockMixin
{
    // START OF CAPTURING DROPS

    @Unique
    @Nullable
    private static WeakReference<ServerPlayer> ko_backpacked$breaker;

    /*
     * First step, capture the breaker as a reference before a block is about to drop its resources. The
     * breaker is only captured if a server player. This later signals that the drops are allowed to
     * be modified and an event will be called.
     */
    @Inject(method = "Lnet/minecraft/world/level/block/Block;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;"))
    private static void ko_backpacked$captureBreaker(BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack stack, CallbackInfo ci)
    {
        if(entity instanceof ServerPlayer player)
        {
            ko_backpacked$breaker = new WeakReference<>(player);
        }
    }

    /*
     * Second step, send out the event to the augment handler but only if the breaker is present. Due
     * to Fabric not having a loot event, to ensure the best compatibility with other mods, each
     * item entity is processed just before it is dropped, rather than collecting, performing logic,
     * then dropping (like the event in NeoForge would do). This is fine because most blocks only
     * drop one item but will add more overhead compared to when using NeoForge.
     */
    @Inject(method = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;setDefaultPickUpDelay()V"),
            cancellable = true
    )
    private static void ko_backpacked$onPopResource(Level level, Supplier<ItemEntity> supplier, ItemStack stack, CallbackInfo ci, @Local(ordinal = 0) ItemEntity entity)
    {
        if(ko_backpacked$breaker != null && ko_backpacked$breaker.get() instanceof ServerPlayer player)
        {
            List<ItemEntity> drops = new ArrayList<>(1);
            drops.add(entity);
            AugmentHandler.onLootDroppedByBlock(drops, player);
            if(drops.isEmpty())
            {
                ci.cancel();
            }
        }
    }

    /*
     * Third step, after all the dropped item entities have been processed, reset the breaker to
     * prevent the custom handling (in the above mixin).
     */
    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/world/entity/Entity;)V"))
    private static void ko_backpacked$afterCaptureBreaker(BlockState blockState, Level level, BlockPos blockPos, BlockEntity blockEntity, Entity entity, ItemStack itemStack, CallbackInfo ci)
    {
        ko_backpacked$breaker = null;
    }

    // END OF CAPTURING DROPS
}
