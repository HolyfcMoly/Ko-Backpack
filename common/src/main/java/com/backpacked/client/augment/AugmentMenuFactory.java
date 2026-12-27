// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.augment;

import com.backpacked.client.gui.screen.widget.popup.PopupMenu;
import com.backpacked.client.gui.screen.widget.popup.PopupMenuHandler;

public interface AugmentMenuFactory<T>
{
    PopupMenu apply(PopupMenuHandler popupHandler, AugmentHolder<T> holder);
}
