// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public interface Icon
{
    int width();

    int height();

    void draw(GuiGraphicsExtractor extractor, int x, int y, int alpha, float partialTick);

    static Icon sprite(Supplier<Identifier> sprite, int width, int height)
    {
        return new Sprite(sprite, width, height);
    }

    record Sprite(Supplier<Identifier> sprite, int width, int height) implements Icon
    {
        @Override
        public void draw(GuiGraphicsExtractor extractor, int x, int y, int alpha, float partialTick)
        {
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, this.sprite.get(), x, y, this.width, this.height, alpha);
        }
    }
}
