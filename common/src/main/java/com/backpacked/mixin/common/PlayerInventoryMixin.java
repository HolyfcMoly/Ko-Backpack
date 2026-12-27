// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.BackpackedInventoryAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class PlayerInventoryMixin
{
    @Inject(method = "removeItem(Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "TAIL"))
    public void ko_backpacked$RemoveItemTail(ItemStack stack, CallbackInfo ci)
    {
        Inventory playerInventory = (Inventory) (Object) this;
        BackpackedInventoryAccess access = (BackpackedInventoryAccess) playerInventory.player;
        for(int i = 0; i < access.ko_backpacked$GetBackpackInventoryCount(); i++)
        {
            BackpackInventory inventory = access.ko_backpacked$GetBackpackInventory(i);
            if(inventory != null)
            {
                for(int j = 0; j < inventory.getContainerSize(); j++)
                {
                    if(inventory.getItem(j) == stack)
                    {
                        inventory.setItem(j, ItemStack.EMPTY);
                        break;
                    }
                }
            }
        }
    }
}
