// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.platform.Services;
import com.backpacked.util.Utils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems
{
    public static final Item BACKPACK = register("backpack", Services.BACKPACK::createBackpackItem, new Item.Properties().stacksTo(1));
    public static final Item UNLOCK_TOKEN = register("unlock_token", Item::new, new Item.Properties());

    public static void init() {}

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties)
    {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Utils.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }
}
