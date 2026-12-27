package com.backpacked.test;

import com.backpacked.BackpackHelper;
import com.backpacked.Config;
import com.backpacked.client.gui.screen.BackpackedConfigScreen;
import com.backpacked.config.BackpackedConfig;
import com.backpacked.config.ConfigFile;
import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.BackpackedInventoryAccess;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Changes the settings of a running world with the settings screen */
final class ConfigScreenTest
{
    static void test(ClientGameTestContext context, TestSingleplayerContext world)
    {
        String language = context.computeOnClient(client -> client.getLanguageManager().getSelected());
        setLanguage(context, "ru_ru");
        int columns = Config.BACKPACK.inventory.size.columns.get();
        int capacity = columns * Config.BACKPACK.inventory.size.rows.get();
        world.getServer().runOnServer(server -> {
            BackpackInventory inventory = inventory(server.getPlayerList().getPlayers().getFirst());
            for(int i = 0; i < inventory.getContainerSize(); i++)
                inventory.setItem(i, new ItemStack(Items.STONE));
            inventory.setChanged();
        });

        context.runOnClient(client -> client.gui.toastManager().clear());

        // Mod Menu opens the same screen
        if(FabricLoader.getInstance().isModLoaded("modmenu"))
        {
            context.runOnClient(client -> {
                try
                {
                    Object screen = Class.forName("com.terraformersmc.modmenu.ModMenu").getMethod("getConfigScreen", String.class, Screen.class).invoke(null, "ko_backpacked", null);
                    check(screen instanceof BackpackedConfigScreen, "Mod Menu opened " + screen);
                }
                catch(ReflectiveOperationException e)
                {
                    throw new AssertionError(e);
                }
            });
        }

        // Every page can be shown and none of the shown names is missing
        open(context);
        for(ConfigFile file : BackpackedConfig.FILES)
        {
            context.runOnClient(client -> widgets(client).stream()
                    .filter(widget -> widget instanceof Button && widget.active && widget.getMessage().getString().equals(title(file).getString()))
                    .findFirst().ifPresent(widget -> press((Button) widget)));
            context.waitTicks(3);
            context.takeScreenshot("config_" + file.name());
            context.runOnClient(client -> {
                for(AbstractWidget widget : widgets(client))
                    check(!widget.getMessage().getString().contains("ko_backpacked.config"), "the name " + widget.getMessage().getString());
            });
        }
        context.runOnClient(client -> press(button(client, CommonComponents.GUI_CANCEL)));

        // Wrong numbers cannot be saved and cancelling keeps the old value
        open(context);
        context.runOnClient(client -> {
            EditBox box = columnsBox(client);
            check(box.getValue().equals(String.valueOf(columns)), "the shown value " + box.getValue());
            box.setValue("1000");
            check(!button(client, CommonComponents.GUI_DONE).active, "a wrong number can be saved");
            box.setValue(String.valueOf(columns - 1));
            check(button(client, CommonComponents.GUI_DONE).active, "a correct number cannot be saved");
            press(button(client, CommonComponents.GUI_CANCEL));
        });
        context.waitTicks(30);
        world.getServer().runOnServer(server -> check(Config.BACKPACK.inventory.size.columns.get() == columns, "cancelled changes were saved"));

        // A smaller backpack must not lose any item
        open(context);
        context.runOnClient(client -> {
            columnsBox(client).setValue(String.valueOf(columns - 1));
            press(button(client, CommonComponents.GUI_DONE));
            check(client.gui.screen() instanceof InventoryScreen, "the previous screen was not opened again");
        });
        context.waitFor(client -> Config.BACKPACK.inventory.size.columns.get() == columns - 1);
        context.waitTicks(20);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            int kept = inventory(player).countItem(Items.STONE);
            int dropped = player.level().getEntities(EntityTypes.ITEM, player.getBoundingBox().inflate(16), entity -> entity.getItem().is(Items.STONE))
                    .stream().mapToInt(entity -> entity.getItem().getCount()).sum();
            int total = kept + dropped + player.getInventory().countItem(Items.STONE);
            check(total == capacity, "the items after shrinking the backpack: " + total + " of " + capacity);
        });
        try
        {
            String file = Files.readString(FabricLoader.getInstance().getConfigDir().resolve("ko_backpacked.backpack.toml"));
            check(file.contains("columns = " + (columns - 1)), "the settings file");
        }
        catch(IOException e)
        {
            throw new AssertionError(e);
        }

        open(context);
        context.runOnClient(client -> {
            columnsBox(client).setValue(String.valueOf(columns));
            press(button(client, CommonComponents.GUI_DONE));
        });
        context.waitFor(client -> Config.BACKPACK.inventory.size.columns.get() == columns);
        context.setScreen(() -> null);
        setLanguage(context, language);
    }

    private static void open(ClientGameTestContext context)
    {
        context.setScreen(() -> new BackpackedConfigScreen(new InventoryScreen(Minecraft.getInstance().player)));
        context.waitTicks(2);
    }

    static void setLanguage(ClientGameTestContext context, String language)
    {
        var reload = context.computeOnClient(client -> {
            client.getLanguageManager().setSelected(language);
            return client.reloadResourcePacks();
        });
        context.waitFor(client -> reload.isDone() && client.gui.overlay() == null, 20 * 120);
    }

    private static Component title(ConfigFile file)
    {
        return Component.translatable("ko_backpacked.config." + file.name());
    }

    private static EditBox columnsBox(Minecraft client)
    {
        String name = Component.translatable("ko_backpacked.config.backpack.inventory.size.columns").getString();
        return (EditBox) widgets(client).stream().filter(widget -> widget instanceof EditBox && widget.getMessage().getString().equals(name)).findFirst().orElseThrow();
    }

    private static Button button(Minecraft client, Component message)
    {
        return (Button) widgets(client).stream().filter(widget -> widget instanceof Button && widget.getMessage().getString().equals(message.getString())).findFirst()
                .orElseThrow(() -> new AssertionError(message.getString() + " is missing in " + client.gui.screen() + ": " + widgets(client).stream().map(widget -> widget.getMessage().getString()).toList()));
    }

    private static void press(Button button)
    {
        button.onPress(null);
    }

    private static List<AbstractWidget> widgets(Minecraft client)
    {
        List<AbstractWidget> widgets = new ArrayList<>();
        collect(client.gui.screen(), widgets);
        return widgets;
    }

    private static void collect(ContainerEventHandler parent, List<AbstractWidget> widgets)
    {
        for(GuiEventListener child : parent.children())
        {
            if(child instanceof ContainerEventHandler container)
                collect(container, widgets);
            else if(child instanceof AbstractWidget widget)
                widgets.add(widget);
        }
    }

    private static BackpackInventory inventory(ServerPlayer player)
    {
        check(!BackpackHelper.getBackpackStack(player, 0).isEmpty(), "the backpack is missing");
        return ((BackpackedInventoryAccess) player).ko_backpacked$GetBackpackInventory(0);
    }

    private static void check(boolean condition, String subject)
    {
        if(!condition)
            throw new AssertionError("Settings screen failed: " + subject);
    }
}
