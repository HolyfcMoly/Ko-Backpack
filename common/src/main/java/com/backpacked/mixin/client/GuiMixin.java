// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.client;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// In MC 26.2, overlayMessageTime/setOverlayMessage moved from Gui to Hud.
@Mixin(Hud.class)
public class GuiMixin
{
    @Shadow
    private int overlayMessageTime;

    @Inject(method = "setOverlayMessage", at = @At(value = "TAIL"))
    private void ko_backpacked$IncreaseDisplayTime(Component message, boolean animate, CallbackInfo ci)
    {
        if(message.getContents() instanceof TranslatableContents contents)
        {
            if(contents.getKey().equals("ko_backpacked.gui.after_equipped_message"))
            {
                // Add an extra two seconds to the display time
                this.overlayMessageTime += 40;
            }
        }
    }
}
