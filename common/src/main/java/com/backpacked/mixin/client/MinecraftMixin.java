package com.backpacked.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.backpacked.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin
{
    @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"), allow = 1, cancellable = true)
    private void ko_backpacked$OnUse(CallbackInfo ci, @Local InteractionHand hand)
    {
        if(ClientEvents.onUse(hand))
        {
            ci.cancel();
        }
    }
}
