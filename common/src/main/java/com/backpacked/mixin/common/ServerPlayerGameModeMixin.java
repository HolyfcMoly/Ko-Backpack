// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.BlockSnapshot;
import com.backpacked.event.BackpackedEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * This mixin captures and posts an event when a block is mined by a player. This mixin has been
 * designed to in a way to support all modloaders. Forge/NeoForge have patches on some of the target
 * methods, which makes it hard to target. The implementation to detect to blocks being mined is
 * spread across different methods and sections to avoid targeting issues.
 * <p>
 * See {@link BackpackedEvents#MINED_BLOCK} for relevant event
 */
@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin
{
    /*******************************
     * Capture mining block events *
     *******************************/

    @Shadow
    @Final
    protected ServerPlayer player;

    @Unique
    private ItemStack ko_backpacked$capturedMinedItem;

    @Unique
    private BlockSnapshot ko_backpacked$blockSnapshot;

    @Inject(method = "destroyBlock", at = @At(value = "HEAD"))
    private void ko_backpacked$OnBlockMined(BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        this.ko_backpacked$capturedMinedItem = this.player.getMainHandItem();
        boolean captureTag = BackpackedEvents.MINED_BLOCK_CAPTURE_TAG.invoker().handle(this.player);
        this.ko_backpacked$blockSnapshot = captureTag ? BlockSnapshot.captureWithTag(this.player.level(), pos) : BlockSnapshot.capture(this.player.level(), pos);
    }

    @Inject(method = "destroyAndAck", at = @At(
        value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerPlayerGameMode;debugLogging(Lnet/minecraft/core/BlockPos;ZILjava/lang/String;)V",
        ordinal = 0))
    private void ko_backpacked$AfterSuccessfulDestroy(BlockPos pos, int action, String message, CallbackInfo ci)
    {
        if(this.ko_backpacked$blockSnapshot != null && this.ko_backpacked$capturedMinedItem != null)
        {
            BackpackedEvents.MINED_BLOCK.invoker().handle(this.ko_backpacked$blockSnapshot, this.ko_backpacked$capturedMinedItem, this.player);
        }
    }

    @Inject(method = "destroyAndAck", at = @At(value = "TAIL"))
    private void ko_backpacked$DestroyTail(BlockPos pos, int action, String message, CallbackInfo ci)
    {
        this.ko_backpacked$blockSnapshot = null;
    }

    /* **************************
     * Use item on block event  *
     ************************** */

    @Unique
    private BlockState ko_backpacked$capturedUseState;

    @Unique
    private ItemStack ko_backpacked$capturedUseItem;

    @Unique
    private CompoundTag ko_backpacked$capturedUseTag;

    @Inject(method = "useItemOn", at = @At(value = "HEAD"))
    private void ko_backpacked$OnUse(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult result, CallbackInfoReturnable<InteractionResult> cir)
    {
        this.ko_backpacked$capturedUseState = level.getBlockState(result.getBlockPos());
        this.ko_backpacked$capturedUseItem = stack.copy();
        if(BackpackedEvents.INTERACTED_WITH_BLOCK_CAPTURE_TAG.invoker().handle(this.ko_backpacked$capturedUseState, this.ko_backpacked$capturedUseItem, player))
        {
            BlockEntity entity = level.getBlockEntity(result.getBlockPos());
            if(entity != null)
            {
                this.ko_backpacked$capturedUseTag = entity.saveWithFullMetadata(level.registryAccess());
            }
        }
    }

    @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/triggers/ItemUsedOnLocationTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemInstance;)V"))
    private void ko_backpacked$BeforeTriggerItem(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult result, CallbackInfoReturnable<InteractionResult> cir)
    {
        if(this.ko_backpacked$capturedUseState != null && this.ko_backpacked$capturedUseItem != null)
        {
            BackpackedEvents.INTERACTED_WITH_BLOCK.invoker().handle(this.ko_backpacked$capturedUseState, this.ko_backpacked$capturedUseItem, this.ko_backpacked$capturedUseTag, player);
            this.ko_backpacked$capturedUseState = null;
            this.ko_backpacked$capturedUseItem = null;
            this.ko_backpacked$capturedUseTag = null;
        }
    }

    @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/triggers/DefaultBlockInteractionTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;)V"))
    private void ko_backpacked$BeforeTriggerDefault(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult result, CallbackInfoReturnable<InteractionResult> cir)
    {
        if(this.ko_backpacked$capturedUseState != null && this.ko_backpacked$capturedUseItem != null)
        {
            BackpackedEvents.INTERACTED_WITH_BLOCK.invoker().handle(this.ko_backpacked$capturedUseState, this.ko_backpacked$capturedUseItem, this.ko_backpacked$capturedUseTag, player);
            this.ko_backpacked$capturedUseState = null;
            this.ko_backpacked$capturedUseItem = null;
            this.ko_backpacked$capturedUseTag = null;
        }
    }
}
