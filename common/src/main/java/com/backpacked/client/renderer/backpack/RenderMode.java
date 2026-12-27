// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack;

/** Controls whether a render pass includes models, effects or both. */
public enum RenderMode
{
    ALL,
    MODELS_ONLY,
    EFFECTS_ONLY;

    public boolean canDrawModels()
    {
        return this == ALL || this == MODELS_ONLY;
    }

    public boolean canShowEffects()
    {
        return this == ALL || this == EFFECTS_ONLY;
    }
}
