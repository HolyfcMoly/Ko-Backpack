// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.inventory.container.BackpackContainerMenu;
import com.backpacked.inventory.container.BackpackManagementMenu;
import com.backpacked.inventory.container.BackpackShelfMenu;
import com.backpacked.inventory.container.data.BackpackContainerData;
import com.backpacked.inventory.container.data.ManagementContainerData;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class ModContainers
{
    public static final MenuType<BackpackContainerMenu> BACKPACK = Registry.register(
            BuiltInRegistries.MENU,
            Utils.id("backpack"),
            new ExtendedMenuType<>(BackpackContainerMenu::new, BackpackContainerData.STREAM_CODEC)
    );

    public static final MenuType<BackpackManagementMenu> MANAGEMENT = Registry.register(
            BuiltInRegistries.MENU,
            Utils.id("management"),
            new ExtendedMenuType<>(BackpackManagementMenu::new, ManagementContainerData.STREAM_CODEC)
    );

    public static final MenuType<BackpackShelfMenu> BACKPACK_SHELF = Registry.register(
            BuiltInRegistries.MENU,
            Utils.id("backpack_shelf"),
            new ExtendedMenuType<>(BackpackShelfMenu::new, ManagementContainerData.STREAM_CODEC)
    );

    public static void init() {}

    public static <D> void open(ServerPlayer player, Component title, D data, MenuConstructor factory)
    {
        player.openMenu(new ExtendedMenuProvider<D>()
        {
            @Override
            public D getScreenOpeningData(ServerPlayer openingPlayer)
            {
                return data;
            }

            @Override
            public Component getDisplayName()
            {
                return title;
            }

            @Override
            @Nullable
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player openingPlayer)
            {
                return factory.createMenu(id, inventory, openingPlayer);
            }
        });
    }
}
