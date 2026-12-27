// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common;

import com.backpacked.BackpackHelper;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModAugmentTypes;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModItems;
import com.backpacked.core.ModAttachments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;


public class BackpackEvents
{
    public static void onPlayerTick(Player player)
    {
        updateBackpackProperties(player);
        applyImmortalCooldown(player);
        updateBackpackScale(player);
    }

    private static void updateBackpackProperties(Player player)
    {
        if(player.level().isClientSide())
            return;

        Optional<CosmeticProperties> cosmeticProperties = player.getAttachedOrCreate(ModAttachments.COSMETIC_PROPERTIES);
        ItemStack realStack = BackpackHelper.getFirstBackpackStack(player);
        if(realStack.is(ModItems.BACKPACK))
        {
            CosmeticProperties realProperties = realStack.get(ModDataComponents.COSMETIC_PROPERTIES);
            if(realProperties == null)
            {
                throw new RuntimeException("BackpackProperties is null. This should not happen!");
            }
            if(cosmeticProperties.isEmpty() || !realProperties.equals(cosmeticProperties.get()))
            {
                player.setAttached(ModAttachments.COSMETIC_PROPERTIES, Optional.of(realProperties));
            }
        }
        else if(cosmeticProperties.isPresent())
        {
            player.setAttached(ModAttachments.COSMETIC_PROPERTIES, Optional.empty());
        }
    }

    private static void applyImmortalCooldown(Player player)
    {
        if(player.level().isClientSide())
            return;

        int cooldown = player.getAttachedOrCreate(ModAttachments.IMMORTAL_COOLDOWN);
        if(cooldown > 0)
        {
            player.setAttached(ModAttachments.IMMORTAL_COOLDOWN, cooldown - 1);
        }
    }

    private static void updateBackpackScale(Player player)
    {
        if(player.level().isClientSide())
            return;

        int scale = BackpackHelper.getBackpackInventoriesWithAugment(player, ModAugmentTypes.GIANT).size();
        player.setAttached(ModAttachments.BACKPACK_SCALE, scale);
    }
}
