package com.backpacked.mixin.client;

import com.backpacked.client.gui.MenuFrame;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin
{
    // The other overloads with an identifier end up in these two
    @ModifyVariable(method = {
        "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
        "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIIII)V"
    }, at = @At("HEAD"), argsOnly = true)
    private Identifier ko_backpacked$SpriteOfFrame(Identifier id)
    {
        return MenuFrame.sprite(id);
    }
}
