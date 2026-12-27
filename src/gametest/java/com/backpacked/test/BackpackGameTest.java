package com.backpacked.test;

import org.lwjgl.sdl.SDLVideo;
import com.mojang.blaze3d.platform.InputConstants;
import com.backpacked.BackpackHelper;
import com.backpacked.Config;
import com.backpacked.client.gui.screen.CustomiseBackpackScreen;
import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.client.gui.screen.widget.FrameworkButton;
import com.backpacked.client.gui.screen.widget.FrameworkEditBox;
import com.backpacked.client.gui.screen.widget.ItemGrid;
import com.backpacked.client.gui.screen.widget.MiniButton;
import com.backpacked.client.gui.screen.widget.popup.PopupMenuHandler;
import com.backpacked.common.ItemCollection;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.augment.impl.FunnellingAugment;
import com.backpacked.common.augment.impl.LootboundAugment;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.core.ModAttachments;
import com.backpacked.core.ModAugmentTypes;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModItems;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.inventory.container.BackpackContainerMenu;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class BackpackGameTest implements FabricClientGameTest
{
    private static final int STONE_COUNT = 3;
    private static final int PLAYER_SLOT = 0;
    private static final int BACKPACK_SLOT = 0;

    @Override
    public void runTest(ClientGameTestContext context)
    {
        if(Boolean.getBoolean("ko_backpacked.test.modpack") || PlayGameTest.ENABLED)
            return; // Uses its own settings instead of the ones of the player

        org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit(); // Applies the mixins of classes that the tests do not load too

        context.runOnClient(client -> {
            if((SDLVideo.SDL_GetWindowFlags(client.getWindow().handle()) & (SDLVideo.SDL_WINDOW_HIDDEN | SDLVideo.SDL_WINDOW_INPUT_FOCUS)) != SDLVideo.SDL_WINDOW_HIDDEN)
                throw new AssertionError("The test window must stay hidden and unfocused");
        });

        Path config = FabricLoader.getInstance().getConfigDir().resolve("ko_backpacked.backpack.toml");
        writeConfig(config, 7, StandardOpenOption.CREATE_NEW);

        TestWorldSave save;
        try(TestSingleplayerContext world = context.worldBuilder().create())
        {
            save = world.getWorldSave();
            world.getServer().runOnServer(server -> {
                var commands = server.getCommands().parseBox();
                for(String name : new String[]{"unlock_backpack", "flush_recall_queue", "force_recall"})
                {
                    if(commands.parse("ko_backpacked:" + name, net.minecraft.commands.ParseContext.of(server.createCommandSourceStack())).isEmpty())
                        throw new AssertionError("Backpacked command was not registered: " + name);
                }
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if(!BackpackHelper.equipBackpack(player, new ItemStack(ModItems.BACKPACK)))
                    throw new AssertionError("Could not equip the test backpack");
                player.getInventory().setItem(PLAYER_SLOT, new ItemStack(Items.STONE, STONE_COUNT));
            });
            context.waitFor(client -> client.player != null && isTestStack(client.player.getInventory().getItem(PLAYER_SLOT)));

            context.getInput().pressKey(ModKeyMappings.KEY_MANAGEMENT);
            context.waitForScreen(BackpackManagementScreen.class);
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(null);

            openBackpack(context, 7);
            context.runOnClient(client -> {
                BackpackContainerMenu menu = (BackpackContainerMenu) client.player.containerMenu;
                Slot slot = menu.slots.stream()
                        .filter(candidate -> candidate.container == client.player.getInventory() && candidate.getContainerSlot() == PLAYER_SLOT)
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("The player slot is missing from the backpack menu"));
                client.gameMode.handleContainerInput(menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
            });
            context.waitFor(client -> client.player.containerMenu instanceof BackpackContainerMenu menu
                    && isTestStack(menu.getBackpackInventory().getItem(BACKPACK_SLOT))
                    && client.player.getInventory().getItem(PLAYER_SLOT).isEmpty());

            waitForServerTransfer(context, world);

            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(null);

            writeConfig(config, 8, StandardOpenOption.TRUNCATE_EXISTING);
            context.waitFor(client -> Config.BACKPACK.inventory.size.columns.get() == 8);
            openBackpack(context, 8);
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(null);
        }

        try(TestSingleplayerContext reopened = save.open())
        {
            openBackpack(context, 8);
            context.waitFor(client -> client.player.containerMenu instanceof BackpackContainerMenu menu
                    && isTestStack(menu.getBackpackInventory().getItem(BACKPACK_SLOT))
                    && client.player.getInventory().getItem(PLAYER_SLOT).isEmpty());
            prepareData(reopened);
        }

        try(TestSingleplayerContext prepared = save.open())
        {
            assertData(prepared);
            testScreens(context, prepared);
            RussianTextTest.test(context, prepared);
        }

        LoggerFactory.getLogger("Backpacked Game Tests").info(
                "PASS: hidden client loaded and reloaded TOML, opened both menus, and recovered the moved stack, the augments and the progress after reopening the world. The item filter works");
    }

    /** Everything that is saved with the player and the backpack */
    private static void prepareData(TestSingleplayerContext world)
    {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ItemStack backpack = BackpackHelper.getBackpackStack(player, 0).copy();
            backpack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, new UnlockableSlots(3).unlockSlots(List.of(0, 1, 2)));
            Augments.set(backpack, Augments.EMPTY.setAugment(Augments.Position.FIRST, new LootboundAugment(true, true))
                    .setAugment(Augments.Position.SECOND, new FunnellingAugment(ItemCollection.EMPTY, FunnellingAugment.Mode.DISALLOW)));
            BackpackHelper.setBackpackStack(player, backpack, 0);
            CompoundTag progress = new CompoundTag();
            progress.putInt("Count", 54);
            player.getAttachedOrCreate(ModAttachments.UNLOCK_TRACKER).getProgressTrackerMap().get(Utils.id("cardboard_box"))
                    .read(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), progress));
        });
    }

    private static void assertData(TestSingleplayerContext world)
    {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ItemStack backpack = BackpackHelper.getBackpackStack(player, 0);
            check(backpack.is(ModItems.BACKPACK), "the equipped backpack");
            check(backpack.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(BackpackGameTest::isTestStack), "the items in the backpack");
            check(BackpackHelper.findAugment(backpack, ModAugmentTypes.FUNNELLING) != null, "the augments");
            check(BackpackHelper.getBackpackUnlockableSlots(player).isUnlocked(0), "the equipment slots");
            TagValueOutput progress = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
            player.getAttachedOrCreate(ModAttachments.UNLOCK_TRACKER).getProgressTrackerMap().get(Utils.id("cardboard_box")).write(progress);
            check(progress.buildResult().getIntOr("Count", 0) == 54, "the unlock progress");
        });
    }

    private static void testScreens(ClientGameTestContext context, TestSingleplayerContext world)
    {
        openBackpack(context, 8);
        context.takeScreenshot("backpack");

        // The settings of the second augment, which is the only kind of small button without an icon
        click(context, screen -> screen.children().stream()
                .filter(child -> child instanceof FrameworkButton button && button.getWidth() == 10 && button.getIcon() == null)
                .skip(1).findFirst());
        click(context, screen -> popupWidget(screen, FrameworkEditBox.class));
        context.getInput().typeChars("apple");
        context.waitTicks(2);
        context.takeScreenshot("item_grid");
        // The first cell of the grid is the exact match
        click(context, screen -> popupWidget(screen, ItemGrid.class), 10, 10);
        context.waitTicks(10);
        context.takeScreenshot("item_grid_selected");
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            var augment = BackpackHelper.findAugment(BackpackHelper.getBackpackStack(player, 0), ModAugmentTypes.FUNNELLING);
            check(augment.isFilteringItem(Items.APPLE), "the item selected in the grid");
        });
        // Remove it again
        click(context, screen -> popupWidget(screen, ItemGrid.class), 10, 10);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);

        // The small buttons are: rename, back to the inventory, appearance
        click(context, screen -> screen.children().stream().filter(MiniButton.class::isInstance).skip(2).findFirst());
        context.waitForScreen(CustomiseBackpackScreen.class);
        context.waitTicks(5);
        context.takeScreenshot("customise");
        context.setScreen(() -> null);

        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        context.waitTicks(5);
        context.takeScreenshot("third_person");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    private static Optional<? extends GuiEventListener> popupWidget(Screen screen, Class<?> type)
    {
        return ((PopupMenuHandler) screen).getPopupMenuController().children().stream().filter(type::isInstance).findFirst();
    }

    static void click(ClientGameTestContext context, Function<Screen, Optional<? extends GuiEventListener>> finder)
    {
        click(context, finder, 5, 5);
    }

    private static void click(ClientGameTestContext context, Function<Screen, Optional<? extends GuiEventListener>> finder, int offsetX, int offsetY)
    {
        moveTo(context, finder, offsetX, offsetY);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    static void moveTo(ClientGameTestContext context, Function<Screen, Optional<? extends GuiEventListener>> finder, int offsetX, int offsetY)
    {
        double[] position = context.computeOnClient(client -> {
            AbstractWidget widget = (AbstractWidget) finder.apply(client.gui.screen()).orElseThrow(() -> new AssertionError("The widget to click is missing"));
            double scale = client.getWindow().getGuiScale();
            return new double[]{(widget.getX() + offsetX) * scale, (widget.getY() + offsetY) * scale};
        });
        context.getInput().setCursorPos(position[0], position[1]);
        context.waitTick();
    }

    private static void check(boolean condition, String subject)
    {
        if(!condition)
            throw new AssertionError("Wrong or missing data: " + subject);
    }

    private static void waitForServerTransfer(ClientGameTestContext context, TestSingleplayerContext world)
    {
        for(int tick = 0; tick < 40; tick++)
        {
            boolean moved = world.getServer().computeOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                return player.containerMenu instanceof BackpackContainerMenu menu
                        && isTestStack(menu.getBackpackInventory().getItem(BACKPACK_SLOT))
                        && player.getInventory().getItem(PLAYER_SLOT).isEmpty();
            });
            if(moved)
                return;
            context.waitTick();
        }
        throw new AssertionError("The server did not move the stack into the backpack");
    }

    private static void writeConfig(Path path, int columns, StandardOpenOption option)
    {
        try
        {
            Files.writeString(path, "[inventory.size]\ncolumns = " + columns + "\nrows = 4\n", option, StandardOpenOption.WRITE);
        }
        catch(IOException e)
        {
            throw new AssertionError("Could not prepare the test TOML", e);
        }
    }

    private static void openBackpack(ClientGameTestContext context, int columns)
    {
        context.getInput().pressKey(ModKeyMappings.KEY_BACKPACK);
        context.waitForScreen(BackpackScreen.class);
        context.runOnClient(client -> {
            BackpackContainerMenu menu = (BackpackContainerMenu) client.player.containerMenu;
            if(menu.getCols() != columns || menu.getRows() != 4)
                throw new AssertionError("The backpack menu did not use the TOML dimensions");
        });
    }

    private static boolean isTestStack(ItemStack stack)
    {
        return stack.is(Items.STONE) && stack.getCount() == STONE_COUNT;
    }
}
