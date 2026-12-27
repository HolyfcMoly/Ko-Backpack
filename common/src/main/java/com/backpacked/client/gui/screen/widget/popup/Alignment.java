// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget.popup;

import net.minecraft.client.gui.navigation.ScreenRectangle;

import java.util.function.BiConsumer;

public enum Alignment
{
    // PLACEMENT_ALIGNMENT
    ABOVE_LEFT((menu, anchorBounds) -> {
        menu.setX(anchorBounds.left());
        menu.setY(anchorBounds.top() - menu.getHeight());
    }),
    ABOVE_RIGHT((menu, anchorBounds) -> {
        menu.setX(anchorBounds.right() - menu.getWidth());
        menu.setY(anchorBounds.top() - menu.getHeight());
    }),
    BELOW_LEFT((menu, anchorBounds) -> {
        menu.setX(anchorBounds.left() - menu.padding());
        menu.setY(anchorBounds.bottom());
    }),
    BELOW_RIGHT((menu, anchorBounds) -> {
        menu.setX(anchorBounds.right() - menu.getWidth() + menu.padding());
        menu.setY(anchorBounds.bottom());
    }),
    END_TOP((menu, anchorBounds) -> {
        menu.setX(anchorBounds.right());
        menu.setY(anchorBounds.top() - menu.padding());
    }),
    END_BOTTOM((menu, anchorBounds) -> {
        menu.setX(anchorBounds.right());
        menu.setY(anchorBounds.bottom() - menu.getHeight() + menu.padding());
    }),
    CENTERED((menu, anchorBounds) -> {
        int x = (anchorBounds.width() - menu.getWidth()) / 2;
        int y = (anchorBounds.height() - menu.getHeight()) / 2;
        menu.setPosition(x, y);
    });

    private final BiConsumer<PopupMenu, ScreenRectangle> aligner;

    Alignment(BiConsumer<PopupMenu, ScreenRectangle> positioner)
    {
        this.aligner = positioner;
    }

    public BiConsumer<PopupMenu, ScreenRectangle> aligner()
    {
        return this.aligner;
    }
}
