// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.toasts;

import com.backpacked.client.gui.MenuFrame;
import com.backpacked.client.backpack.ClientBackpack;
import com.backpacked.client.gui.screen.CustomiseBackpackScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class UnlockBackpackToast implements Toast
{
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("toast/recipe");
    private static final Component TITLE = Component.translatable("ko_backpacked.toast.unlocked_backpack").withStyle(ChatFormatting.GOLD);

    private static final Component FRAME_TITLE = Component.translatable("ko_backpacked.toast.unlocked_frame").withStyle(ChatFormatting.GOLD);
    private final ClientBackpack backpack;
    private final Component name;
    private Visibility visibility;

    public UnlockBackpackToast(ClientBackpack backpack)
    {
        this.backpack = backpack;
        this.name = Component.translatable(backpack.getTranslationKey()).withStyle(ChatFormatting.DARK_GRAY);
    }

    @Override
    public Visibility getWantedVisibility()
    {
        return this.visibility;
    }

    @Override
    public void update(ToastManager toastManager, long delta)
    {
        this.visibility = delta >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, Font font, long delta)
    {
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        extractor.text(font, this.backpack.isFrame() ? FRAME_TITLE : TITLE, 35, 7, 0xFFFFFFFF, false);
        extractor.text(font, this.name, 35, 18, 0xFFFFFFFF, false);
        if(this.backpack.isFrame())
        {
            MenuFrame.extractIcon(extractor, this.backpack.getId(), 8, 7, 18);
            return;
        }
        int tickCount = Math.toIntExact(delta / 50L);
        float partialTick = (float) (delta % 50L) / 50F;
        CustomiseBackpackScreen.extractBackpackPictureInPicture(Minecraft.getInstance(), extractor, this.backpack, 0, 0, SLOT_HEIGHT, SLOT_HEIGHT, partialTick, tickCount);

    }
}
