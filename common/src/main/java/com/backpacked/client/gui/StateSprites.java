// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui;

import net.minecraft.resources.Identifier;

public record StateSprites(Identifier defaultSprite, Identifier hoveredSprite, Identifier selectedSprite, Identifier selectedHoveredSprite)
{
    public StateSprites(Identifier defaultSprite, Identifier hoveredSprite, Identifier selectedSprite)
    {
        this(defaultSprite, hoveredSprite, selectedSprite, selectedSprite);
    }

    public StateSprites(Identifier defaultSprite, Identifier hoveredSprite)
    {
        this(defaultSprite, hoveredSprite, defaultSprite, hoveredSprite);
    }

    public Identifier get(boolean isSelected, boolean hovered)
    {
        if(isSelected) return hovered ? this.selectedHoveredSprite : this.selectedSprite;
        return hovered ? this.hoveredSprite : this.defaultSprite;
    }
}
