// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.event.BackpackedEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public class ResultSlotMixin
{
    @Shadow
    @Final
    private Player player;

    @Shadow
    private int removeCount;

    @Inject(method = "checkTakeAchievements", at = @At(value = "HEAD"))
    private void ko_backpacked$OnItemCrafted(ItemStack stack, CallbackInfo ci)
    {
        if(this.removeCount > 0 && this.player instanceof ServerPlayer serverPlayer)
        {
            BackpackedEvents.CRAFTED_ITEM.invoker().handle(serverPlayer, stack);
        }
    }
}
