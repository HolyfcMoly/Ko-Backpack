// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin;

import com.backpacked.entity.LootCapture;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin
{
    @Inject(method = "dropAllDeathLoot", at = @At(value = "HEAD"))
    private void ko_backpacked$OnDropLootPre(ServerLevel level, DamageSource source, CallbackInfo ci)
    {
        if(source.getEntity() instanceof ServerPlayer player)
        {
            ((LootCapture) this).ko_backpacked$StartCapturingDrop(player);
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At(value = "TAIL"))
    private void ko_backpacked$OnDropLootPost(ServerLevel level, DamageSource source, CallbackInfo ci)
    {
        ((LootCapture) this).ko_backpacked$EndCapturingDrop();
    }

    @Inject(method = "die", at = @At(value = "TAIL"))
    private void ko_backpacked$OnDropLootPost(DamageSource source, CallbackInfo ci)
    {
        // Back up just in-case other mods somehow cancel dropAllDeathLoot
        ((LootCapture) this).ko_backpacked$EndCapturingDrop();
    }
}
