// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.client;

import com.backpacked.client.gui.screen.widget.ItemGrid;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets the item grid position its own rows. */
@Mixin(AbstractSelectionList.class)
public class AbstractSelectionListMixin
{
    @Inject(method = "getFirstEntryY", at = @At(value = "HEAD"), cancellable = true)
    private void ko_backpacked$getFirstRowY(CallbackInfoReturnable<Integer> cir)
    {
        if((Object) this instanceof ItemGrid<?> grid)
        {
            cir.setReturnValue(grid.getFirstRowY());
        }
    }

    @Inject(method = "repositionEntries", at = @At(value = "HEAD"), cancellable = true)
    private void ko_backpacked$repositionRows(CallbackInfo ci)
    {
        if((Object) this instanceof ItemGrid<?> grid)
        {
            grid.repositionRows();
            ci.cancel();
        }
    }
}
