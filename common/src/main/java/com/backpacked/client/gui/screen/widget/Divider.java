// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.backpacked.client.gui.MenuFrame;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.CommonComponents;
import org.jetbrains.annotations.Nullable;

public class Divider extends AbstractWidget
{
    private Divider(Orientation orientation, int size)
    {
        super(0, 0, orientation == Orientation.HORIZONTAL ? size : 1, orientation == Orientation.VERTICAL ? size : 1, CommonComponents.EMPTY);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        extractor.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), MenuFrame.dividerColour());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info)
    {
        return false; // Prevents clicking
    }

    @Nullable
    public ComponentPath nextFocusPath(FocusNavigationEvent event)
    {
        return null;
    }

    public enum Orientation
    {
        VERTICAL, HORIZONTAL;
    }

    public static Divider horizontal(int size)
    {
        return new Divider(Orientation.HORIZONTAL, size);
    }

    public static Divider vertical(int size)
    {
        return new Divider(Orientation.VERTICAL, size);
    }
}
