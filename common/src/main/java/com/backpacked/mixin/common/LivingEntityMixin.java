// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.WanderingTraderEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.backpacked.Config;
import com.backpacked.common.augment.AugmentHandler;
import com.backpacked.common.challenge.impl.KillMobChallenge;
import com.backpacked.core.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin
{
    @ModifyExpressionValue(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack ko_backpacked$CheckBackpackForTotem(ItemStack original, @Local(ordinal = 0) InteractionHand hand)
    {
        if(!original.is(Items.TOTEM_OF_UNDYING) && hand == InteractionHand.OFF_HAND)
        {
            LivingEntity entity = (LivingEntity) (Object) this;
            if(entity instanceof Player player)
            {
                ItemStack stack = AugmentHandler.locateTotemOfUndying(player);
                if(!stack.isEmpty())
                {
                    player.setAttached(ModAttachments.IMMORTAL_COOLDOWN, Config.AUGMENTS.immortal.cooldown.get());
                    return stack;
                }
            }
        }
        return original;
    }

    /* Not at the end, because the dying ender dragon is never marked as dead */
    @Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;handleKillingBlow()V"))
    private void ko_backpacked$OnDeath(DamageSource source, CallbackInfo ci)
    {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(!entity.level().isClientSide())
        {
            KillMobChallenge.Tracker.onLivingEntityDeath(entity, source);
        }
    }

    @Inject(method = "tick", at = @At(value = "HEAD"))
    private void ko_backpacked$TickHead(CallbackInfo ci)
    {
        WanderingTraderEvents.onTickLivingEntity((LivingEntity) (Object) this);
    }
}
