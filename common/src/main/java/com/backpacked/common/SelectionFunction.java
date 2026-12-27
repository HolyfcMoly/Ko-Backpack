// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

/** Selects a cost by interpolation or by clamping the index to the configured range. */
public enum SelectionFunction
{
    LINEAR_INTERPOLATION,
    INDEX_WITH_CLAMP
}
