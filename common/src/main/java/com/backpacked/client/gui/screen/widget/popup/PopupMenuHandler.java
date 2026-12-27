// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget.popup;

public interface PopupMenuHandler
{
    PopupMenuController getPopupMenuController();

    default boolean hasPopupMenu()
    {
        return this.getPopupMenuController().isOpened();
    }
}
