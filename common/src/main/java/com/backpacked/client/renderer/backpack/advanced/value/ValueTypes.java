// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.renderer.backpack.advanced.value;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.Map;

public final class ValueTypes
{
    private static final BiMap<Identifier, Value.Type> SOURCES = HashBiMap.create();

    public static void register(Value.Type type)
    {
        Value.Type existing = SOURCES.putIfAbsent(type.id(), type);
        if(existing != null)
            throw new IllegalStateException("Source already registered: " + type.id());
    }

    public static Map<Identifier, Value.Type> getAll()
    {
        return Collections.unmodifiableMap(SOURCES);
    }
}
