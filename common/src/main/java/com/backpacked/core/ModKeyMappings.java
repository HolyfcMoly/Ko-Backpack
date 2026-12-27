// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.mojang.blaze3d.platform.InputConstants;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class ModKeyMappings
{
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Utils.id("ko_backpacked"));
    public static final KeyMapping KEY_BACKPACK = new KeyMapping("key.ko_backpacked.open_backpack", InputConstants.KEY_B, CATEGORY);
    public static final KeyMapping KEY_MANAGEMENT = new KeyMapping("key.ko_backpacked.open_management", InputConstants.KEY_V, CATEGORY);

    public static void init()
    {
        KeyMapping.Category.register(CATEGORY.id());
        KeyMappingHelper.registerKeyMapping(KEY_BACKPACK);
        KeyMappingHelper.registerKeyMapping(KEY_MANAGEMENT);
    }

}
