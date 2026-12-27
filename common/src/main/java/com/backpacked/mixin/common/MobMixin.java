// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.event.BackpackedEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

/**
 * This mixin injects a detection method to determine if the player fed an animal. This basically
 * just checks if the item after the interaction is different. If a change is detected, an event is
 * posted.
 * <p>
 * See {@link BackpackedEvents#FEED_ANIMAL} for relevant event
 */
@Mixin(Mob.class)
public class MobMixin
{
    @Unique
    private ItemStack ko_backpacked$capturedFood;

    @Inject(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private void ko_backpacked$OnMobInteractPre(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir)
    {
        Mob mob = (Mob) (Object) this;
        if(mob instanceof Animal animal)
        {
            ItemStack heldItem = player.getItemInHand(hand);
            if(animal.isFood(heldItem))
            {
                this.ko_backpacked$capturedFood = player.getItemInHand(hand).copy();
            }
        }
    }

    @Inject(method = "interact", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/Mob;mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"), locals = LocalCapture.CAPTURE_FAILHARD)
    private void ko_backpacked$OnMobInteractPost(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir, InteractionResult result)
    {
        if(result.consumesAction() && this.ko_backpacked$capturedFood != null)
        {
            Mob mob = (Mob) (Object) this;
            if(mob instanceof Animal animal)
            {
                BackpackedEvents.FEED_ANIMAL.invoker().handle(animal, player);
            }
        }
        this.ko_backpacked$capturedFood = null;
    }
}
