// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack;

/** Identifies where a backpack is drawn so renderers can select scene-specific behavior. */
public enum Scene
{
    CUSTOMISATION_MENU,
    ON_ENTITY,
    ON_SHELF,
    ITEM;

    public boolean isCustomisationMenu()
    {
        return this == Scene.CUSTOMISATION_MENU;
    }
}
