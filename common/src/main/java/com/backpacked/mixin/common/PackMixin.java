// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.packs.AddonPack;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Pack.class)
public class PackMixin
{
    @Inject(method = "readMetaAndCreate", at = @At(value = "HEAD"), cancellable = true)
    private static void readMetaAndCreate(PackLocationInfo info, Pack.ResourcesSupplier supplier, PackType type, PackSelectionConfig config, CallbackInfoReturnable<Pack> packCallback)
    {
        AddonPack.tryAndReadAddonPack(info, supplier, type).ifPresent(packCallback::setReturnValue);
    }
}
