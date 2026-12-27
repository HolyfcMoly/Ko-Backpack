// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.util.Utils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class ModSounds
{
    public static final SoundEvent ITEM_BACKPACK_PLACE = register("item.backpack.place");
    public static final SoundEvent AUGMENT_LOOTBOUND_TAKE_ITEM = register("augment.ko_backpacked.lootbound.take_item");

    public static void init() {}

    private static SoundEvent register(String name)
    {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, Utils.id(name), SoundEvent.createVariableRangeEvent(Utils.id(name)));
    }
}
