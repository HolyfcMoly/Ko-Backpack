// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import net.minecraft.network.chat.Component;

/** Provides the display name and explanatory text for a UI option. */
public interface LabelAndDescription
{
    Component label();

    Component description();
}
