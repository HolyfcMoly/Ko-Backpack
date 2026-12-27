// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin;

import com.backpacked.BackpackHelper;
import com.backpacked.Config;
import com.backpacked.common.augment.AugmentHandler;
import com.backpacked.common.augment.impl.RecallAugment;
import com.backpacked.core.ModAugmentTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class FabricPlayerMixin
{
    @Inject(method = "getProjectile", at = @At(value = "RETURN"), cancellable = true)
    public void ko_backpacked$LocateAmmo(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir)
    {
        Player player = (Player) (Object) this;
        ItemStack ammo = AugmentHandler.locateAmmunition(player, weapon, cir.getReturnValue());
        if(!ammo.isEmpty())
        {
            cir.setReturnValue(ammo);
        }
    }

    @Inject(method = "dropEquipment", at = @At(value = "TAIL"))
    private void ko_backpacked$DropBackpack(CallbackInfo ci)
    {
        Player player = (Player) (Object) this;
        if(!(player instanceof ServerPlayer serverPlayer))
            return;

        if(serverPlayer.level().getGameRules().get(GameRules.KEEP_INVENTORY))
            return;

        if(Config.BACKPACK.equipable.keepOnDeath.get())
            return;

        NonNullList<ItemStack> removed = BackpackHelper.removeAllBackpacks(player);
        for(int index = 0; index < removed.size(); index++)
        {
            ItemStack stack = removed.get(index);
            if(!stack.isEmpty())
            {
                RecallAugment augment = BackpackHelper.findAugment(stack, ModAugmentTypes.RECALL);
                if(augment != null && AugmentHandler.recallBackpack(serverPlayer, index, stack, augment)) {
                    continue;
                }
                ItemEntity entity = player.createItemStackToDrop(stack, true, false);
                if(entity != null)
                    player.level().addFreshEntity(entity);
            }
        }
    }
}
