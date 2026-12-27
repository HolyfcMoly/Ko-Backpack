// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.integrations.jei;

import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.common.augment.impl.EmptyAugment;
import com.backpacked.core.ModItems;
import com.backpacked.core.ModRegistries;
import com.backpacked.util.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class Plugin implements IModPlugin
{
    @Override
    public Identifier getPluginUid()
    {
        return Utils.id("plugin");
    }

    /** Augments are chosen in the backpack instead of being crafted, so they are listed on the information page of the backpack */
    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        List<Component> pages = new ArrayList<>();
        pages.add(Component.translatable("ko_backpacked.jei.augments"));
        ModRegistries.AUGMENT_TYPES.stream().filter(type -> type != EmptyAugment.TYPE).sorted()
                .forEach(type -> pages.add(Component.empty().append(type.name().copy().withStyle(ChatFormatting.BOLD)).append("\n").append(type.description()).append("\n")));
        registration.addIngredientInfo(ModItems.BACKPACK, pages.toArray(Component[]::new));
        registration.addIngredientInfo(ModItems.UNLOCK_TOKEN, Component.translatable("ko_backpacked.jei.unlock_token"));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration)
    {
        registration.addGenericGuiContainerHandler(BackpackScreen.class, new BackpackScreenHandler());
        registration.addGenericGuiContainerHandler(BackpackManagementScreen.class, new BackpackManagementScreenHandler());
    }
}
