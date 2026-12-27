// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.Map;

public final class RendererTypes
{
    private static final BiMap<Identifier, BackpackRenderer.Type> SOURCES = HashBiMap.create();

    public static void register(BackpackRenderer.Type type)
    {
        BackpackRenderer.Type registeredType = SOURCES.putIfAbsent(type.id(), type);
        if(registeredType != null)
            throw new IllegalStateException("Renderer already registered: " + type.id());
    }

    public static Map<Identifier, BackpackRenderer.Type> getAll()
    {
        return Collections.unmodifiableMap(SOURCES);
    }
}
