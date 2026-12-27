// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

/** Bit flags for tooltip visibility and refresh behavior. */
@SuppressWarnings("PointlessBitwiseExpression")
public final class TooltipOptions
{
    public static final int DISABLE_TOOLTIP_WHEN_WIDGET_INACTIVE = 1 << 0;
    public static final int REBUILD_TOOLTIP_ON_SHIFT = 1 << 1;
}
