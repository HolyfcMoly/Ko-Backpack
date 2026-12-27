// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.Constants;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabs
{
    public static void init()
    {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Utils.id("creative_tab"), FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Constants.MOD_ID))
            .icon(() -> new ItemStack(ModItems.BACKPACK))
            .displayItems((params, output) -> BuiltInRegistries.ITEM.stream()
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Constants.MOD_ID))
                .forEach(output::accept))
            .build());
    }
}
