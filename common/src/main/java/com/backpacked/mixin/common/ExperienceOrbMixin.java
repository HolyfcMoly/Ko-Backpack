// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.augment.AugmentHandler;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public class ExperienceOrbMixin
{
    @Inject(method = "playerTouch", at = @At(value = "HEAD"))
    private void ko_backpacked$OnPlayerTouch(Player player, CallbackInfo ci)
    {
        ExperienceOrb orb = (ExperienceOrb) (Object) this;
        if(!orb.level().isClientSide() && player.takeXpDelay == 0)
        {
            AugmentHandler.onPlayerPickupExperienceOrb(player, orb);
        }
    }
}
