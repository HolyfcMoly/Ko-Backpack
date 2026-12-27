// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.client;

import com.backpacked.client.gui.screen.widget.FrameworkEditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public class EditBoxMixin
{
    @Shadow
    private int textY;

    @Shadow
    @Final
    private Font font;

    /* Vanilla only centers the text vertically when the box has a border */
    @Inject(method = "updateTextPosition", at = @At(value = "TAIL"))
    private void ko_backpacked$centerVertically(CallbackInfo ci)
    {
        EditBox box = (EditBox) (Object) this;
        if(box instanceof FrameworkEditBox.Impl && this.font != null)
        {
            this.textY = box.getY() + (box.getHeight() - 8) / 2;
        }
    }
}
