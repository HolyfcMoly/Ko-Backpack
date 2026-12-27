// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import com.backpacked.client.SpriteProvider;
import com.backpacked.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;

public enum UnlockableSlotMode implements SpriteProvider
{
    ENABLED(Utils.id("backpack/lock_enabled"), ChatFormatting.GREEN, "ko_backpacked.unlockable_slot_mode.enabled"),
    PURCHASABLE(Utils.id("backpack/lock_purchasable"), ChatFormatting.GOLD, "ko_backpacked.unlockable_slot_mode.purchasable"),
    DISABLED(Utils.id("backpack/lock_disabled"), ChatFormatting.RED, "ko_backpacked.unlockable_slot_mode.disabled");

    private final Identifier texture;
    private final ChatFormatting format;
    private final String key;

    UnlockableSlotMode(Identifier texture, ChatFormatting format, String key)
    {
        this.texture = texture;
        this.format = format;
        this.key = key;
    }

    @Override
    public Identifier getSprite(boolean active, boolean hovered)
    {
        return this.texture;
    }

    public ChatFormatting getFormat()
    {
        return this.format;
    }

    public String getKey()
    {
        return this.key;
    }
}
