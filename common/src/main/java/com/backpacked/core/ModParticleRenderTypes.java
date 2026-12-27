// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.util.Utils;
import net.minecraft.client.particle.ParticleRenderType;

public class ModParticleRenderTypes
{
    // ParticleRenderType now also requires a shorthand identifier alongside the name (MC 26.2).
    public static final ParticleRenderType FARMHAND_PLANT = new ParticleRenderType(Utils.id("ko_backpacked_farmhand_plant").toString(), "ko_backpacked_farmhand_plant");
}
