// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.CreativeModeTabAccess;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin implements CreativeModeTabAccess
{
    @Shadow
    @Final
    private CreativeModeTab.DisplayItemsGenerator displayItemsGenerator;

    @Override
    public CreativeModeTab.DisplayItemsGenerator ko_backpacked$displayItemsGenerator()
    {
        return this.displayItemsGenerator;
    }
}
