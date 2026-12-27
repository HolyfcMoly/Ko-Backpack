// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import net.minecraft.resources.Identifier;

public interface SpriteProvider
{
    Identifier getSprite(boolean isActive, boolean hovered);
}
