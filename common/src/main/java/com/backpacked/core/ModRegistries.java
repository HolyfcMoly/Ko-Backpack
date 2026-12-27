// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.augment.AugmentType;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ModRegistries
{
    public static final Registry<AugmentType<?>> AUGMENT_TYPES = FabricRegistryBuilder
        .create(ResourceKey.<AugmentType<?>>createRegistryKey(Utils.id("augment_types")))
        .attribute(RegistryAttribute.SYNCED)
        .buildAndRegister();
}
