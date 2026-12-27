// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.event.BackpackedEvents;
import com.backpacked.event.BackpackedInteractAccess;
import net.minecraft.advancements.triggers.PlayerInteractTrigger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PlayerInteractTrigger.class)
public class PlayerInteractTriggerMixin
{
    @Inject(method = "trigger", at = @At(value = "HEAD"))
    private void ko_backpacked$OnTriggerHead(ServerPlayer player, ItemStack stack, Entity entity, CallbackInfo ci)
    {
        BackpackedInteractAccess access = (BackpackedInteractAccess) player;
        List<Identifier> capturedIds = access.getBackpacked$CapturedInteractIds();
        if(!capturedIds.isEmpty())
        {
            BackpackedEvents.INTERACTED_WITH_ENTITY.invoker().handle(player, stack, entity, capturedIds);
            capturedIds.clear();
        }
    }
}
