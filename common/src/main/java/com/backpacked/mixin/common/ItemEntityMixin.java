// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.BackpackHelper;
import com.backpacked.Config;
import com.backpacked.common.augment.impl.ImbuedHideAugment;
import com.backpacked.core.ModAugmentTypes;
import com.backpacked.core.ModItems;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public class ItemEntityMixin
{
    @Inject(method = "fireImmune", at = @At(value = "HEAD"), cancellable = true)
    public void ko_backpacked$FireImmuneHead(CallbackInfoReturnable<Boolean> cir)
    {
        ItemEntity entity = (ItemEntity) (Object) this;
        ItemStack stack = entity.getItem();
        if(stack.is(ModItems.BACKPACK))
        {
            ImbuedHideAugment augment = BackpackHelper.findAugment(stack, ModAugmentTypes.IMBUED_HIDE);
            if(augment != null && Config.AUGMENTS.imbuedHide.fireImmunity.get())
            {
                cir.setReturnValue(true);
            }
        }
    }
}
