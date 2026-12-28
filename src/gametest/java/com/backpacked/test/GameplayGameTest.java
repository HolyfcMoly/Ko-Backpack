package com.backpacked.test;

import org.lwjgl.sdl.SDLVideo;
import com.mojang.blaze3d.platform.InputConstants;
import com.backpacked.config.ConfigValue;
import com.backpacked.Config;
import com.backpacked.block.ShelfBlock;
import com.backpacked.blockentity.ShelfBlockEntity;
import com.backpacked.client.renderer.backpack.LivingEntityDataState;
import net.minecraft.world.entity.monster.zombie.Zombie;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.backpacked.client.gui.screen.widget.FrameworkButton;
import com.backpacked.network.message.MessageBackpackCosmetics;
import com.backpacked.item.BackpackItem;
import com.backpacked.BackpackHelper;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.client.gui.screen.widget.BackpackSlotButton;
import com.backpacked.client.gui.screen.widget.MiniButton;
import com.backpacked.common.ItemCollection;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.augment.impl.EmptyAugment;
import com.backpacked.common.augment.impl.FunnellingAugment;
import com.backpacked.common.augment.impl.LootboundAugment;
import com.backpacked.common.backpack.Backpack;
import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.common.challenge.impl.KillMobChallenge;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModItems;
import com.backpacked.data.pickpocket.TraderPickpocketing;
import com.backpacked.data.unlock.UnlockManager;
import com.backpacked.data.unlock.UnlockTracker;
import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.BackpackedInventoryAccess;
import com.backpacked.inventory.ManagementInventory;
import com.backpacked.inventory.container.BackpackContainerMenu;
import com.backpacked.common.WanderingTraderEvents;
import com.backpacked.util.Utils;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.backpacked.client.ClientRegistry;
import com.backpacked.client.StandaloneModels;
import com.backpacked.client.backpack.ClientBackpack;
import com.backpacked.client.gui.screen.CustomiseBackpackScreen;
import com.backpacked.common.MovementType;
import com.backpacked.common.Pagination;
import com.backpacked.network.message.MessageUnlockSlot;
import com.backpacked.network.play.ServerPlayHandler;
import com.backpacked.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ItemContainerContents;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.event.BackpackedEvents;
import net.minecraft.client.CameraType;
import net.minecraft.locale.Language;
import net.minecraft.world.level.biome.Biomes;
import java.util.Map;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** Item pickup, the wandering trader, the entity challenges and, if installed, JEI */
public final class GameplayGameTest implements FabricClientGameTest
{
    private static final Logger LOG = LoggerFactory.getLogger("Backpacked Game Tests");

    @Override
    public void runTest(ClientGameTestContext context)
    {
        if(PlayGameTest.ENABLED)
            return;

        try(TestSingleplayerContext world = context.worldBuilder().create())
        {
            try
            {
                world.getServer().runCommand("gamerule minecraft:spawn_mobs false");
                world.getServer().runOnServer(server -> {
                    ItemStack backpack = new ItemStack(ModItems.BACKPACK);
                    check(BackpackHelper.equipBackpack(player(server), backpack), "equip");
                    resetBackpack(server);
                });
                testInventoryButtons(context, world);
                testLooks(context, world);
                testFaces(context, world);
                testFrames(context, world);
                testLargest(context, world);
                testAllAugmentBays(context, world);
                testOtherPlayer(context, world);
                testShulkerBox(context, world);
                testShelves(context, world);
                testPickup(context, world);
                testPickupUnderLoad(context, world);
                testTrader(context, world);
                world.getServer().runOnServer(GameplayGameTest::testEncodingDuringUnlock);
                testChallenges(context, world);
                ConfigScreenTest.test(context, world);
                LOG.info("PASS: settings screen");
                if(FabricLoader.getInstance().isModLoaded("jei"))
                {
                    JeiTestPlugin.test(context);
                    LOG.info("PASS: JEI");
                }
                if(Boolean.getBoolean("ko_backpacked.test.modpack"))
                {
                    LOG.info("PASS: modpack");
                    Runtime.getRuntime().halt(0); // Closing the world hangs in the test API with some mods
                }
            }
            catch(Throwable e)
            {
                // Closing the world of a failed test can hang
                LOG.error("Failed", e);
                Runtime.getRuntime().halt(1);
            }
        }
        LOG.info("PASS: item pickup, wandering trader and entity challenges");
    }

    /** From the inventory of the player into the backpack and back */
    private static void testInventoryButtons(ClientGameTestContext context, TestSingleplayerContext world)
    {
        context.runOnClient(client -> check((SDLVideo.SDL_GetWindowFlags(client.getWindow().handle()) & (SDLVideo.SDL_WINDOW_HIDDEN | SDLVideo.SDL_WINDOW_FULLSCREEN)) == SDLVideo.SDL_WINDOW_HIDDEN, "the test window must stay hidden"));
        world.getServer().runOnServer(server -> {
            resetBackpack(server);
            player(server).inventoryMenu.getCraftSlots().setItem(0, new ItemStack(Items.APPLE));
        });
        for(boolean recipeBook : new boolean[]{false, true})
        {
            context.setScreen(() -> new InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
            context.waitTicks(3);
            if(recipeBook)
                context.runOnClient(client -> widget(client, ImageButton.class).onPress(null));
            context.waitTicks(3);
            context.takeScreenshot("inventory_button_" + recipeBook);
            double[] position = context.computeOnClient(client -> {
                BackpackSlotButton button = widget(client, BackpackSlotButton.class);
                double scale = client.getWindow().getGuiScale();
                return new double[]{(button.getX() + 9) * scale, (button.getY() + 9) * scale};
            });
            context.getInput().setCursorPos(position[0], position[1]);
            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
            context.waitForScreen(BackpackScreen.class);
            context.waitTicks(3);
            context.takeScreenshot("back_button");
            context.runOnClient(client -> widget(client, MiniButton.class, 1).onPress(null));
            context.waitForScreen(InventoryScreen.class);
            context.waitTicks(3);
            world.getServer().runOnServer(server -> check(player(server).containerMenu == player(server).inventoryMenu, "the server did not return to the inventory"));
        }
        context.runOnClient(client -> widget(client, ImageButton.class).onPress(null));
        context.setScreen(() -> null);
        world.getServer().runOnServer(server -> {
            check(player(server).getInventory().countItem(Items.APPLE) == 1, "the item of the crafting grid");
            player(server).getInventory().clearContent();
        });
    }

    private static <T extends net.minecraft.client.gui.components.AbstractWidget> T widget(net.minecraft.client.Minecraft client, Class<T> type)
    {
        return widget(client, type, 0);
    }

    private static <T extends net.minecraft.client.gui.components.AbstractWidget> T widget(net.minecraft.client.Minecraft client, Class<T> type, int index)
    {
        return client.gui.screen().children().stream().filter(type::isInstance).map(type::cast).skip(index).findFirst().orElseThrow();
    }

    /** Every backpack has a model, a name and descriptions, and can be looked at on the screenshots */
    private static void testLooks(ClientGameTestContext context, TestSingleplayerContext world)
    {
        world.getServer().runCommand("time set noon");
        List<Identifier> ids = context.computeOnClient(client -> {
            List<ClientBackpack> backpacks = ClientRegistry.instance().getBackpacks();
            check(backpacks.stream().filter(Backpack::isFrame).count() == 9 && backpacks.size() == 29, "the number of backpacks and frames: " + backpacks.size());
            for(ClientBackpack backpack : backpacks)
            {
                check(!backpack.isErrored(), "the conditions of " + backpack.getId());
                check(backpack.isFrame() || StandaloneModels.getModel(backpack.getBaseModel()) != null && StandaloneModels.getModel(backpack.getStrapsModel()) != null, "the models of " + backpack.getId());
                for(String suffix : backpack.getUnlockChallenge().isPresent() ? new String[]{"", ".desc", ".unlock"} : new String[]{"", ".desc"})
                    check(Language.getInstance().has(backpack.getTranslationKey() + suffix), "the text " + backpack.getTranslationKey() + suffix);
            }
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return backpacks.stream().filter(backpack -> !backpack.isFrame()).map(Backpack::getId).toList();
        });
        for(Identifier id : ids)
        {
            world.getServer().runOnServer(server -> {
                ItemStack stack = BackpackHelper.getBackpackStack(player(server), 0).copy();
                stack.set(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT.setCosmetic(id));
                BackpackHelper.setBackpackStack(player(server), stack, 0);
            });
            context.waitTicks(4);
            context.takeScreenshot("look_" + id.getPath());
        }
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        context.setScreen(() -> new CustomiseBackpackScreen(0, Map.of(), CosmeticProperties.DEFAULT, false, Map.of()));
        for(int i = 0; i < 4; i++)
        {
            context.waitTicks(3);
            context.takeScreenshot("looks_list");
            context.getInput().setCursorPos(480, 240);
            for(int row = 0; row < 5; row++) // One row for every turn of the wheel
                context.getInput().scroll(-1);
        }
        context.setScreen(() -> null);
    }

    /** Verity notices monsters and pain */
    private static void testFaces(ClientGameTestContext context, TestSingleplayerContext world)
    {
        world.getServer().runOnServer(server -> {
            ItemStack stack = BackpackHelper.getBackpackStack(player(server), 0).copy();
            stack.set(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT.setCosmetic(Utils.id("verity")));
            BackpackHelper.setBackpackStack(player(server), stack, 0);
        });
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        checkFace(context, 0, 0);
        int zombie = world.getServer().computeOnServer(server -> {
            Zombie entity = create(player(server), EntityTypes.ZOMBIE);
            entity.setNoAi(true);
            entity.snapTo(player(server).position().add(3, 0, 3));
            player(server).level().addFreshEntity(entity);
            return entity.getId();
        });
        checkFace(context, 0, 1);
        context.takeScreenshot("face_scared");
        world.getServer().runCommand("damage @p 1 minecraft:generic");
        checkFace(context, 1, 1);
        context.takeScreenshot("face_hurt");
        world.getServer().runOnServer(server -> player(server).level().getEntity(zombie).discard());
        context.waitTicks(45);
        checkFace(context, 0, 0);
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    private static void checkFace(ClientGameTestContext context, double hurt, double monster)
    {
        context.waitTicks(4);
        context.runOnClient(client -> {
            LivingEntityDataState state = LivingEntityDataState.create(client.player, 1F);
            check(state.recentlyHurt() == hurt && state.monsterNearby().getAsDouble() == monster, "hurt " + state.recentlyHurt() + ", monster " + state.monsterNearby().getAsDouble() + " instead of " + hurt + ", " + monster);
        });
    }

    /** The frames of the menu: every one can be opened and chosen, a locked one is refused by the server */
    private static void testFrames(ClientGameTestContext context, TestSingleplayerContext world)
    {
        List<Identifier> frames = context.computeOnClient(client -> ClientRegistry.instance().getBackpacks().stream().filter(Backpack::isFrame).map(Backpack::getId).sorted().toList());
        Identifier locked = frames.getFirst();
        context.runOnClient(client -> {
            ClientPlayNetworking.send(new MessageBackpackCosmetics(0, CosmeticProperties.DEFAULT.setFrame(Optional.of(locked))));
            ClientPlayNetworking.send(new MessageBackpackCosmetics(0, CosmeticProperties.DEFAULT.setCosmetic(locked)));
        });
        context.waitTicks(3);
        world.getServer().runOnServer(server -> check(properties(server).equals(CosmeticProperties.DEFAULT) || properties(server).frame().isEmpty() && !properties(server).cosmetic().equals(Optional.of(locked)), "a locked frame was accepted"));

        List<Optional<Identifier>> all = new java.util.ArrayList<>(frames.stream().map(Optional::of).toList());
        all.addFirst(Optional.empty());
        for(Optional<Identifier> frame : all)
        {
            world.getServer().runOnServer(server -> {
                ItemStack stack = BackpackHelper.getBackpackStack(player(server), 0).copy();
                stack.set(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT.setFrame(frame));
                BackpackHelper.setBackpackStack(player(server), stack, 0);
                BackpackItem.openBackpack(player(server), player(server), 0);
            });
            context.waitForScreen(BackpackScreen.class);
            context.waitTicks(4);
            String name = frame.map(id -> id.getPath()).orElse("frame_default");
            context.takeScreenshot(name);
            context.runOnClient(client -> check(((BackpackContainerMenu) client.player.containerMenu).getFrame().equals(frame), "the frame of the opened backpack"));
        }

        // The panels, the title and its button fit every size
        int columns = Config.BACKPACK.inventory.size.columns.get(), rows = Config.BACKPACK.inventory.size.rows.get();
        for(int[] size : new int[][]{{1, 1}, {9, 1}, {9, 3}, {12, 6}, {15, 6}, {columns, rows}})
        {
            world.getServer().runOnServer(server -> {
                setValue(Config.BACKPACK.inventory.size.columns, size[0]);
                setValue(Config.BACKPACK.inventory.size.rows, size[1]);
                player(server).closeContainer();
                BackpackItem.openBackpack(player(server), player(server), 0);
            });
            context.waitTicks(4);
            context.takeScreenshot("size_" + size[0] + "x" + size[1]);
        }

        // The buttons beside the backpack open the list of the frames and the list of the backpacks
        context.runOnClient(client -> widget(client, MiniButton.class, 3).onPress(null));
        context.waitForScreen(CustomiseBackpackScreen.class);
        for(int i = 0; i < 2; i++)
        {
            context.waitTicks(3);
            context.takeScreenshot("frames_list");
            context.getInput().setCursorPos(480, 240);
            context.getInput().scroll(-5);
        }
        context.runOnClient(client -> widget(client, FrameworkButton.class, 3).onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0, false)));
        context.waitTicks(3);
        context.takeScreenshot("frames_to_backpacks");
        context.runOnClient(client -> check(!CustomiseBackpackScreen.showFrames, "switching to the backpacks"));
        context.setScreen(() -> null);

        // An unlocked frame is accepted, kept in the saved item and opened again
        world.getServer().runOnServer(server -> UnlockManager.getTracker(player(server)).orElseThrow().unlockBackpack(locked));
        context.runOnClient(client -> ClientPlayNetworking.send(new MessageBackpackCosmetics(0, CosmeticProperties.DEFAULT.setFrame(Optional.of(locked)))));
        context.waitTicks(3);
        world.getServer().runOnServer(server -> {
            check(properties(server).frame().equals(Optional.of(locked)), "an unlocked frame was refused");
            var json = CosmeticProperties.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, properties(server)).getOrThrow();
            check(CosmeticProperties.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json).getOrThrow().equals(properties(server)), "saving the frame");
            json.getAsJsonObject().remove("frame"); // As saved by the versions without frames
            check(CosmeticProperties.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json).getOrThrow().frame().isEmpty(), "loading an old backpack");
        });
    }

    /** The largest size that can be set: every slot is reachable and kept */
    private static void testLargest(ClientGameTestContext context, TestSingleplayerContext world)
    {
        int columns = Config.BACKPACK.inventory.size.columns.get(), rows = Config.BACKPACK.inventory.size.rows.get();
        int scale = context.computeOnClient(client -> client.options.guiScale().get());
        int last = BackpackContainerMenu.MAX_COLUMNS * BackpackContainerMenu.MAX_ROWS - 1;
        context.runOnClient(client -> {
            client.options.guiScale().set(1);
            client.resizeGui();
        });
        world.getServer().runOnServer(server -> {
            setValue(Config.BACKPACK.inventory.size.columns, BackpackContainerMenu.MAX_COLUMNS);
            setValue(Config.BACKPACK.inventory.size.rows, BackpackContainerMenu.MAX_ROWS);
            resetBackpack(server);
            check(inventory(player(server)).getContainerSize() == last + 1, "the size of the largest backpack: " + inventory(player(server)).getContainerSize());
            resetBackpack(server); // The first one still counted the slots of the smaller backpack
            player(server).getInventory().setItem(0, new ItemStack(Items.DIAMOND, 7));
            BackpackItem.openBackpack(player(server), player(server), 0);
        });
        context.waitForScreen(BackpackScreen.class);
        context.waitTicks(4);
        double[] position = context.computeOnClient(client -> {
            BackpackContainerMenu menu = (BackpackContainerMenu) client.player.containerMenu;
            var from = menu.slots.stream().filter(slot -> slot.container == client.player.getInventory() && slot.getContainerSlot() == 0).findFirst().orElseThrow();
            client.gameMode.handleContainerInput(menu.containerId, from.index, 0, ContainerInput.PICKUP, client.player);
            var to = menu.slots.stream().filter(slot -> slot.container != client.player.getInventory() && slot.getContainerSlot() == last).findFirst().orElseThrow();
            var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) client.gui.screen();
            return new double[]{screen.leftPos + to.x + 8, screen.topPos + to.y + 8};
        });
        context.getInput().setCursorPos(position[0], position[1]);
        context.waitTick();
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(4);
        context.takeScreenshot("size_largest");
        context.setScreen(() -> null);
        context.waitTicks(2);
        world.getServer().runOnServer(server -> {
            check(inventory(player(server)).getItem(last).is(Items.DIAMOND), "the last slot of the largest backpack");
            ItemStack stack = BackpackHelper.getBackpackStack(player(server), 0);
            var json = ItemStack.CODEC.encodeStart(server.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), stack).getOrThrow();
            ItemStack loaded = ItemStack.CODEC.parse(server.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), json).getOrThrow();
            check(loaded.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(item -> item.is(Items.DIAMOND) && item.getCount() == 7), "saving the largest backpack");
            inventory(player(server)).clearContent();
            setValue(Config.BACKPACK.inventory.size.columns, columns);
            setValue(Config.BACKPACK.inventory.size.rows, rows);
            resetBackpack(server);
            resetBackpack(server);
        });
        context.runOnClient(client -> {
            client.options.guiScale().set(scale);
            client.resizeGui();
        });
    }

    /** The setting that unlocks all augment bays shows them, and turning it off locks them again */
    private static void testAllAugmentBays(ClientGameTestContext context, TestSingleplayerContext world)
    {
        for(boolean all : new boolean[]{true, false})
        {
            world.getServer().runOnServer(server -> {
                setValue(Config.BACKPACK.augmentBays.unlockAllAugmentBays, all);
                BackpackHelper.getBackpackStack(player(server), 0).set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, new UnlockableSlots(3));
                BackpackItem.openBackpack(player(server), player(server), 0);
            });
            context.waitForScreen(BackpackScreen.class);
            context.waitTicks(4);
            context.takeScreenshot("augment_bays_" + (all ? "all" : "locked"));
            context.runOnClient(client -> {
                long buttons = client.gui.screen().children().stream().filter(child -> child instanceof FrameworkButton button && button.getWidth() == 20 && button.getHeight() == 20).count();
                check(buttons == 3, "3 augment buttons with all bays unlocked = " + all + ", found " + buttons);
                var bays = ((BackpackContainerMenu) client.player.containerMenu).getAugmentBayController();
                check(IntStream.range(0, 3).allMatch(bay -> bays.isSlotUnlocked(bay) == all), "the state of the bays with all bays unlocked = " + all);
            });
            context.setScreen(() -> null);
            context.waitTicks(2);
        }
        world.getServer().runOnServer(GameplayGameTest::resetBackpack);
    }

    /** Only the owner unlocks the slots of a worn backpack, everyone unlocks those in a dock */
    private static void testOtherPlayer(ClientGameTestContext context, TestSingleplayerContext world)
    {
        world.getServer().runCommand("gamemode creative @p"); // Unlocks for free
        int locked = 20;
        for(String who : List.of("other", "owner", "dock"))
        {
            world.getServer().runOnServer(server -> {
                ServerPlayer player = player(server);
                BackpackInventory inventory = inventory(player);
                ItemStack backpack = BackpackHelper.getBackpackStack(player, 0);
                backpack.set(ModDataComponents.UNLOCKABLE_SLOTS, new UnlockableSlots(inventory.getContainerSize()).unlockSlots(List.of(0, 1, 2)));
                boolean dock = who.equals("dock");
                Services.BACKPACK.openBackpackScreen(player, inventory, dock ? -1 : player.getId(), dock ? -1 : 0, Config.BACKPACK.inventory.size.columns.get(), Config.BACKPACK.inventory.size.rows.get(), who.equals("owner"),
                    backpack.get(ModDataComponents.UNLOCKABLE_SLOTS), Pagination.NONE, Augments.EMPTY, Component.literal(who), UnlockableSlots.NONE, java.util.Optional.empty());
            });
            context.waitForScreen(BackpackScreen.class);
            context.waitTicks(4);
            double[] position = context.computeOnClient(client -> {
                var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) client.gui.screen();
                var slot = client.player.containerMenu.getSlot(locked);
                double scale = client.getWindow().getGuiScale();
                return new double[]{(screen.leftPos + slot.x + 8) * scale, (screen.topPos + slot.y + 8) * scale};
            });
            context.getInput().setCursorPos(position[0], position[1]);
            context.waitTicks(3);
            context.takeScreenshot("unlock_" + who);
            context.getInput().holdMouseFor(InputConstants.MOUSE_BUTTON_LEFT, 40);
            context.waitTicks(4);
            boolean expected = !who.equals("other");
            world.getServer().runOnServer(server -> {
                if(!expected) // A changed client can still ask for it
                    ServerPlayHandler.handleUnlockSlot(new MessageUnlockSlot(List.of(locked)), player(server));
                check(BackpackHelper.getBackpackStack(player(server), 0).get(ModDataComponents.UNLOCKABLE_SLOTS).isUnlocked(locked) == expected, "unlocking a slot as " + who);
            });
            context.setScreen(() -> null);
            context.waitTicks(2);
        }
        world.getServer().runCommand("gamemode survival @p");
        world.getServer().runOnServer(GameplayGameTest::resetBackpack);
    }

    /** A filled shulker box goes into the backpack and back with everything in it, a backpack does not */
    private static void testShulkerBox(ClientGameTestContext context, TestSingleplayerContext world)
    {
        world.getServer().runOnServer(server -> {
            ItemStack box = new ItemStack(Items.SHULKER_BOX);
            box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(IntStream.range(0, 27).mapToObj(i -> new ItemStack(Items.DIAMOND, i + 1)).toList()));
            player(server).getInventory().clearContent();
            player(server).getInventory().setItem(0, box);
            player(server).getInventory().setItem(1, new ItemStack(ModItems.BACKPACK));
            BackpackItem.openBackpack(player(server), player(server), 0);
        });
        context.waitForScreen(BackpackScreen.class);
        context.waitTicks(4);
        ItemStack before = world.getServer().computeOnServer(server -> player(server).getInventory().getItem(0).copy());
        for(int i = 0; i < 2; i++)
        {
            int from = i;
            context.runOnClient(client -> {
                var slot = client.player.containerMenu.slots.stream().filter(s -> s.container == client.player.getInventory() && s.getContainerSlot() == from).findFirst().orElseThrow();
                client.gameMode.handleContainerInput(client.player.containerMenu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
            });
        }
        context.waitTicks(4);
        context.takeScreenshot("shulker_box");
        world.getServer().runOnServer(server -> {
            check(countInBackpack(player(server), ModItems.BACKPACK) == 0 && player(server).getInventory().countItem(Items.SHULKER_BOX) == 0, "a shulker box fits and a backpack does not");
            var ops = server.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
            ItemStack loaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, BackpackHelper.getBackpackStack(player(server), 0)).getOrThrow()).getOrThrow();
            check(loaded.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(item -> ItemStack.matches(item, before)), "saving a filled shulker box");
        });
        context.runOnClient(client -> {
            var slot = client.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.SHULKER_BOX)).findFirst().orElseThrow();
            client.gameMode.handleContainerInput(client.player.containerMenu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
        });
        context.waitTicks(4);
        world.getServer().runOnServer(server -> {
            check(countInBackpack(player(server), Items.SHULKER_BOX) == 0 && IntStream.range(0, 36).anyMatch(i -> ItemStack.matches(player(server).getInventory().getItem(i), before)), "taking the filled shulker box back");
            player(server).getInventory().clearContent();
        });
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    /** Every shelf with every backpack, then the backpacks on the ground and in the hand */
    private static void testShelves(ClientGameTestContext context, TestSingleplayerContext world)
    {
        List<Identifier> looks = context.computeOnClient(client -> ClientRegistry.instance().getBackpacks().stream().filter(backpack -> !backpack.isFrame()).map(Backpack::getId).toList());
        List<Block> shelves = net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream().filter(ShelfBlock.class::isInstance).toList();
        check(shelves.size() == 10 && looks.size() == 20, "the number of shelves");
        BlockPos start = world.getServer().computeOnServer(server -> player(server).blockPosition());
        BlockPos wall = start.offset(5, 0, 5);
        world.getServer().runOnServer(server -> {
            var level = player(server).level();
            player(server).getInventory().clearContent();
            for(int x = -1; x <= 10; x++)
                for(int y = 0; y < 4; y++)
                    level.setBlockAndUpdate(wall.offset(-x, y, 1), Blocks.SMOOTH_STONE.defaultBlockState());
            for(int i = 0; i < 30; i++)
            {
                BlockPos pos = wall.offset(-(i % 10), i / 10, 0);
                level.setBlockAndUpdate(pos, shelves.get(i % 10).defaultBlockState().setValue(ShelfBlock.FACING, net.minecraft.core.Direction.NORTH));
                if(i < 20)
                    ((ShelfBlockEntity) level.getBlockEntity(pos)).setBackpack(look(looks.get(i)));
            }
            for(int i = 0; i < 2; i++)
            {
                BlockPos pos = wall.offset(-3 - 2 * i, 3, 0);
                level.setBlockAndUpdate(pos, com.backpacked.core.ModBlocks.BACKPACK_DOCK.defaultBlockState().setValue(com.backpacked.block.BackpackDockBlock.FACING, net.minecraft.core.Direction.SOUTH));
                if(i == 0)
                    ((com.backpacked.blockentity.BackpackDockBlockEntity) level.getBlockEntity(pos)).setBackpackOrPop(look(Utils.id("cogwheel")));
            }
        });
        context.getInput().lookAt(0F, 0F);
        context.waitTicks(10);
        for(int i = 0; i < 8; i++)
        {
            context.takeScreenshot("shelves_" + i);
            context.waitTicks(9);
        }
        world.getServer().runCommand(String.format(java.util.Locale.ROOT, "tp @p %d %d %f 0 25", start.getX(), start.getY() + 1, start.getZ() + 2.5));
        context.waitTicks(5);
        context.takeScreenshot("shelves_near");
        world.getServer().runOnServer(server -> ((ShelfBlockEntity) player(server).level().getBlockEntity(wall.offset(-5, 0, 0))).openShelfManagement(player(server)));
        context.waitForScreen(com.backpacked.client.gui.screen.inventory.BackpackShelfScreen.class);
        context.waitTicks(5);
        context.takeScreenshot("shelf_menu");
        context.setScreen(() -> null);
        context.waitTicks(5);

        // Put on and take from a shelf with the use key
        BlockPos empty = wall.offset(-5, 2, 0);
        world.getServer().runCommand(String.format(java.util.Locale.ROOT, "tp @p %d %d %f 0 0", empty.getX(), start.getY() + 1, start.getZ() + 3.5));
        world.getServer().runOnServer(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, look(looks.getFirst())));
        context.waitTicks(5);
        context.getInput().lookAt(0F, -18F);
        context.waitTicks(3);
        context.getInput().pressKey(options -> options.keyUse);
        context.waitTicks(10);
        world.getServer().runOnServer(server -> check(((ShelfBlockEntity) player(server).level().getBlockEntity(empty)).getBackpack().is(ModItems.BACKPACK) && player(server).getMainHandItem().isEmpty(), "putting a backpack on the shelf"));
        context.getInput().lookAt(0F, -27F);
        context.waitTicks(3);
        context.getInput().pressKey(options -> options.keyUse);
        context.waitTicks(10);
        world.getServer().runOnServer(server -> {
            check(((ShelfBlockEntity) player(server).level().getBlockEntity(empty)).getBackpack().isEmpty() && player(server).getInventory().countItem(ModItems.BACKPACK) == 1, "taking the backpack from the shelf");
            for(int i = 0; i < 20; i++)
                player(server).level().setBlockAndUpdate(wall.offset(-(i % 10), i / 10, 0), Blocks.AIR.defaultBlockState());
            check(itemsOnGround(player(server)).stream().filter(entity -> entity.getItem().is(ModItems.BACKPACK)).count() == 20, "the backpacks of broken shelves: " + itemsOnGround(player(server)).size());
            itemsOnGround(player(server)).forEach(Entity::discard);
            for(int x = -1; x <= 10; x++)
                for(int y = 0; y < 4; y++)
                    for(int z = 0; z < 2; z++)
                        player(server).level().setBlockAndUpdate(wall.offset(-x, y, z), Blocks.AIR.defaultBlockState());
            player(server).getInventory().clearContent();
            for(int i = 0; i < 20; i++)
            {
                ItemEntity entity = new ItemEntity(player(server).level(), start.getX() + 2.7 - i % 7 * .9, start.getY(), start.getZ() + 2.4 + i / 7 * 1.1, look(looks.get(i)), 0, 0, 0);
                entity.setNeverPickUp();
                player(server).level().addFreshEntity(entity);
            }
        });
        world.getServer().runCommand(String.format(java.util.Locale.ROOT, "tp @p %f %d %f 0 30", start.getX() + .5, start.getY(), start.getZ() + .5));
        context.waitTicks(15);
        for(int i = 0; i < 4; i++)
        {
            context.takeScreenshot("ground_" + i);
            context.waitTicks(9);
        }
        world.getServer().runOnServer(server -> itemsOnGround(player(server)).forEach(Entity::discard));
        context.getInput().lookAt(0F, 0F);
        for(Identifier id : looks)
        {
            world.getServer().runOnServer(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, look(id)));
            context.waitTicks(12);
            context.takeScreenshot("hand_" + id.getPath());
        }
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        context.waitTicks(4);
        context.takeScreenshot("hand_front");
        context.runOnClient(client -> {
            client.options.setCameraType(CameraType.FIRST_PERSON);
        });
        world.getServer().runOnServer(server -> {
            player(server).getInventory().clearContent();
            resetBackpack(server);
        });
    }

    private static ItemStack look(Identifier id)
    {
        ItemStack stack = new ItemStack(ModItems.BACKPACK);
        stack.set(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT.setCosmetic(id));
        return stack;
    }

    /** Only in memory, the file of the settings is not changed */
    private static <T> void setValue(ConfigValue<T> setting, T value)
    {
        try
        {
            var field = ConfigValue.class.getDeclaredField("value");
            field.setAccessible(true);
            field.set(setting, value);
        }
        catch(ReflectiveOperationException e)
        {
            throw new AssertionError(e);
        }
    }

    private static CosmeticProperties properties(MinecraftServer server)
    {
        return BackpackHelper.getBackpackStack(player(server), 0).getOrDefault(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT);
    }

    private static void testPickup(ClientGameTestContext context, TestSingleplayerContext world)
    {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);

            // A lowered filter limit used to crash the game
            var ids = new HashSet<>(List.of(Items.STONE, Items.DIRT, Items.SAND).stream().map(net.minecraft.core.registries.BuiltInRegistries.ITEM::getKey).toList());
            check(new ItemCollection(ids).limit(1).ids().size() == 1, "limiting the filter");

            // Saved in the same tick as the pickup
            dropAtPlayer(player, new ItemStack(Items.DIAMOND, 3)).playerTouch(player);
            check(countInBackpack(player, Items.DIAMOND) == 3, "pickup into the backpack");
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
            player.saveWithoutId(output);
            check(output.buildResult().getCompoundOrEmpty("fabric:attachments").toString().contains("minecraft:diamond"), "saving right after a pickup");

            // Unequipped in the same tick as the pickup
            dropAtPlayer(player, new ItemStack(Items.EMERALD, 2)).playerTouch(player);
            ItemStack backpack = new ManagementInventory(player).removeItemNoUpdate(0);
            check(backpack.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(stack -> stack.is(Items.EMERALD)), "unequipping right after a pickup");
            check(BackpackHelper.equipBackpack(player, backpack), "equipping again");

            // The filter
            resetBackpack(server);
            Augments augments = Augments.get(BackpackHelper.getBackpackStack(player, 0));
            FunnellingAugment allowDirt = new FunnellingAugment(ItemCollection.EMPTY, FunnellingAugment.Mode.ALLOW).addItemFilter(Items.DIRT);
            Augments.set(BackpackHelper.getBackpackStack(player, 0), augments.setAugment(Augments.Position.FIRST, allowDirt));
            dropAtPlayer(player, new ItemStack(Items.DIRT, 5)).playerTouch(player);
            dropAtPlayer(player, new ItemStack(Items.SAND, 5)).playerTouch(player);
            check(countInBackpack(player, Items.DIRT) == 5 && countInBackpack(player, Items.SAND) == 0 && player.getInventory().countItem(Items.SAND) == 5, "the pickup filter");

            // Lootbound takes the drops of a mined block directly
            resetBackpack(server);
            BlockPos pos = player.blockPosition().offset(2, 0, 0);
            player.level().setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            check(player.gameMode.destroyBlock(pos), "mining a block");
            check(countInBackpack(player, Items.DIRT) == 1, "drops of a mined block");
        });
        context.waitTicks(5);
        context.runOnClient(client -> check(client.player != null, "the client after the pickups"));
    }

    private static void testPickupUnderLoad(ClientGameTestContext context, TestSingleplayerContext world)
    {
        List<Item> kinds = List.of(Items.COBBLESTONE, Items.DIRT, Items.GRAVEL, Items.OAK_LOG);
        world.getServer().runOnServer(GameplayGameTest::resetBackpack);
        context.waitTicks(40);
        double idle = averageTickMillis(context, world);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            for(int i = 0; i < 1000; i++)
                dropAtPlayer(player, new ItemStack(kinds.get(i % kinds.size()), 1 + i % 7));
        });
        int expected = IntStream.range(0, 1000).map(i -> 1 + i % 7).sum();
        context.waitTicks(100);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            int total = 0;
            for(Item kind : kinds)
            {
                total += countInBackpack(player, kind) + player.getInventory().countItem(kind);
                total += itemsOnGround(player).stream().filter(entity -> entity.getItem().is(kind)).mapToInt(entity -> entity.getItem().getCount()).sum();
            }
            check(total == expected, "the item count after 1000 pickups, expected " + expected + " but was " + total);
            LOG.info("1000 drops: backpack {}, inventory {}, ground entities {}", kinds.stream().mapToInt(kind -> countInBackpack(player, kind)).sum(),
                    kinds.stream().mapToInt(kind -> player.getInventory().countItem(kind)).sum(), itemsOnGround(player).size());
        });

        // Worst case: everything is full, so each entity around the player is tested every tick
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            itemsOnGround(player).forEach(Entity::discard);
            for(int i = 0; i < player.getInventory().getNonEquipmentItems().size(); i++)
                player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
            BackpackInventory inventory = inventory(player);
            for(int i = 0; i < inventory.getContainerSize(); i++)
                inventory.setItem(i, new ItemStack(Items.STONE, 64));
            ItemEntity entity = dropAtPlayer(player, new ItemStack(Items.DIAMOND_SWORD));
            for(int i = 0; i < 20000; i++) entity.playerTouch(player); // Warm up
            long start = System.nanoTime();
            for(int i = 0; i < 20000; i++) entity.playerTouch(player);
            double micros = (System.nanoTime() - start) / 20000.0 / 1000.0;
            check(entity.isAlive() && entity.getItem().getCount() == 1, "the item left on the ground when everything is full");
            LOG.info("PERF: {} us per item that does not fit", String.format("%.2f", micros));
            check(micros < 50, "the pickup speed");
            entity.discard();
            for(int i = 0; i < 500; i++)
                dropAtPlayer(player, new ItemStack(Items.DIAMOND_SWORD)); // Not stackable, so they never merge
        });
        context.waitTicks(120);
        double loaded = averageTickMillis(context, world);
        LOG.info("PERF: server tick {} ms idle, {} ms with 500 items on a full player", String.format("%.2f", idle), String.format("%.2f", loaded));
        check(loaded < 25, "the server tick time");
        world.getServer().runOnServer(server -> {
            itemsOnGround(player(server)).forEach(Entity::discard);
            player(server).getInventory().clearContent();
            resetBackpack(server);
        });
    }

    private static void testTrader(ClientGameTestContext context, TestSingleplayerContext world)
    {
        // Natural spawns decide themselves if they carry a backpack
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            int equipped = 0;
            for(int i = 0; i < 60; i++)
            {
                WanderingTrader trader = create(player, EntityTypes.WANDERING_TRADER);
                player.level().addFreshEntity(trader);
                TraderPickpocketing data = TraderPickpocketing.get(trader).orElseThrow();
                check(data.isInitialized(), "the trader was not initialised");
                if(data.isBackpackEquipped()) equipped++;
                trader.discard();
            }
            check(equipped > 10 && equipped < 50, "the share of traders with a backpack: " + equipped + "/60");
        });

        // Sneak up from behind. Yaw 0 looks at positive z
        context.getInput().holdKey(options -> options.keyShift);
        context.waitTicks(3);
        int id = world.getServer().computeOnServer(server -> {
            ServerPlayer player = player(server);
            WanderingTrader trader = create(player, EntityTypes.WANDERING_TRADER);
            trader.setNoAi(true);
            trader.snapTo(player.getX(), player.getY(), player.getZ() + 2.0, 0F, 0F);
            trader.setYBodyRot(0F);
            trader.setYHeadRot(0F);
            TraderPickpocketing data = TraderPickpocketing.get(trader).orElseThrow();
            data.setInitialized();
            data.setBackpackEquipped(true);
            player.level().addFreshEntity(trader);
            return trader.getId();
        });
        context.getInput().lookAt(0F, 4F);
        context.waitFor(client -> client.level.getEntity(id) instanceof WanderingTrader trader
                && TraderPickpocketing.get(trader).map(TraderPickpocketing::isBackpackEquipped).orElse(false));
        context.waitTicks(10);
        context.takeScreenshot("trader");
        context.getInput().pressKey(options -> options.keyUse);
        context.waitForScreen(BackpackScreen.class);
        context.waitTicks(3);
        context.takeScreenshot("trader_backpack");
        context.runOnClient(client -> {
            BackpackContainerMenu menu = (BackpackContainerMenu) client.player.containerMenu;
            var slot = menu.slots.stream().filter(s -> s.container != client.player.getInventory() && s.hasItem()).findFirst().orElseThrow();
            client.gameMode.handleContainerInput(menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
        });
        context.waitTicks(5);
        world.getServer().runOnServer(server -> {
            WanderingTrader trader = (WanderingTrader) player(server).level().getEntity(id);
            check(!player(server).getInventory().isEmpty(), "the stolen item");
            long left = IntStream.range(0, trader.getInventory().getContainerSize()).filter(i -> !trader.getInventory().getItem(i).isEmpty()).count();
            check(left == trader.getInventory().getContainerSize() - 1, "the loot of the trader");
            check(TraderPickpocketing.get(trader).orElseThrow().getDetectedPlayers().isEmpty(), "a sneaking player was detected");
        });
        context.setScreen(() -> null);
        context.waitTicks(2);
        context.getInput().releaseKey(options -> options.keyShift);

        // Seen from the front
        world.getServer().runOnServer(server -> {
            WanderingTrader trader = (WanderingTrader) player(server).level().getEntity(id);
            player(server).closeContainer();
            trader.snapTo(trader.getX(), trader.getY(), trader.getZ(), 180F, 0F);
            trader.setYBodyRot(180F);
            trader.setYHeadRot(180F);
        });
        context.waitTicks(5);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            WanderingTrader trader = (WanderingTrader) player.level().getEntity(id);
            TraderPickpocketing data = TraderPickpocketing.get(trader).orElseThrow();
            check(data.getDetectedPlayers().containsKey(player), "the visible player was not detected");
            WanderingTraderEvents.openBackpack(trader, player);
            check(player.containerMenu == player.inventoryMenu && data.isDislikedPlayer(player), "a detected thief must be rejected");
            player.getInventory().clearContent();
            trader.setYBodyRot(50F);
            trader.setYHeadRot(50F);
        });
        context.waitTicks(10);
        context.takeScreenshot("trader_side");
        world.getServer().runOnServer(server -> player(server).level().getEntity(id).discard());
    }

    private static void testChallenges(ClientGameTestContext context, TestSingleplayerContext world)
    {
        // The wrong entities do not count
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            KillMobChallenge.Tracker.onLivingEntityDeath(create(player, EntityTypes.ZOMBIE), player.damageSources().playerAttack(player));
            breed(player, EntityTypes.COW);
            for(int i = 0; i < 10; i++)
                interact(player, EntityTypes.VILLAGER, Items.GOLD_INGOT);
            interact(player, EntityTypes.PANDA, Items.BAMBOO); // Wrong biome
            mine(player, Blocks.DIRT, 100);
        });
        context.waitTicks(3);
        world.getServer().runOnServer(server -> check(unlocked(server).equals(Set.of("frame_chinese_new_year")), "unlocked by the wrong entities: " + unlocked(server)));

        BlockPos pos = world.getServer().computeOnServer(server -> player(server).blockPosition());
        world.getServer().runCommand("fillbiome %d %d %d %d %d %d minecraft:bamboo_jungle".formatted(pos.getX() - 8, pos.getY() - 4, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8));
        world.getServer().runOnServer(server -> {
            ServerPlayer player = player(server);
            interact(player, EntityTypes.PANDA, Items.BAMBOO);
            KillMobChallenge.Tracker.onLivingEntityDeath(create(player, EntityTypes.ENDER_DRAGON), player.damageSources().playerAttack(player));
            for(int i = 0; i < 5; i++)
                interact(player, EntityTypes.PIGLIN, Items.GOLD_INGOT);
            for(int i = 0; i < 10; i++)
                interact(player, EntityTypes.SHEEP, Items.SHEARS);
            breed(player, EntityTypes.TURTLE);
            mine(player, Blocks.OAK_LOG, 100);
            mine(player, Blocks.SCULK, 50);
            breed(player, EntityTypes.AXOLOTL);
            for(int i = 0; i < 25; i++)
                KillMobChallenge.Tracker.onLivingEntityDeath(create(player, EntityTypes.BLAZE), player.damageSources().playerAttack(player));
            BackpackedEvents.EXPLORE_UPDATE.invoker().handle(Biomes.MUSHROOM_FIELDS, player);
            for(int i = 0; i < 50; i++)
                BackpackedEvents.PLAYER_TRAVEL.invoker().handle(player, 100 * 100, i % 2 == 0 ? MovementType.WALK : MovementType.SPRINT);

            // The frames
            mine(player, Blocks.SNOW_BLOCK, 100);
            mine(player, Blocks.COPPER_ORE, 50);
            mine(player, Blocks.DEEPSLATE_COPPER_ORE, 50);
            BackpackedEvents.CRAFTED_ITEM.invoker().handle(player, new ItemStack(Items.JACK_O_LANTERN, 10));
            BackpackedEvents.CRAFTED_ITEM.invoker().handle(player, new ItemStack(Items.CLOCK, 5));
            for(var biome : List.of(Biomes.CHERRY_GROVE, Biomes.END_HIGHLANDS, Biomes.DEEP_DARK))
                BackpackedEvents.EXPLORE_UPDATE.invoker().handle(biome, player);
            for(int i = 0; i < 20; i++)
                BackpackedEvents.PLAYER_TRAVEL.invoker().handle(player, 100 * 100, MovementType.SWIM);
            for(int i = 0; i < 15; i++)
                KillMobChallenge.Tracker.onLivingEntityDeath(create(player, EntityTypes.WITHER_SKELETON), player.damageSources().playerAttack(player));

            WanderingTrader trader = create(player, EntityTypes.WANDERING_TRADER);
            var offer = trader.getOffers().getFirst();
            MerchantMenu menu = new MerchantMenu(1, player.getInventory(), trader);
            menu.getSlot(0).set(offer.getCostA().copy());
            menu.getSlot(1).set(offer.getCostB().copy());
            check(menu.getSlot(2).hasItem(), "the trade offer");
            menu.getSlot(2).onTake(player, menu.getSlot(2).getItem().copy());
        });
        context.waitTicks(3);
        world.getServer().runOnServer(server -> {
            Set<String> expected = Set.of("bamboo_basket", "cardboard_box", "end_crystal", "piglin_pack", "sheep_plush", "turtle_shell", "wandering_bag",
                    "sculk_heart", "aquarium", "nether_forge", "mushroom_house", "verity", "cogwheel", "frame_new_year", "frame_halloween", "frame_sakura", "frame_end", "frame_deep_dark",
                    "frame_ocean", "frame_nether", "frame_copper");
            check(unlocked(server).containsAll(expected), "the unlocked backpacks: " + unlocked(server));
            player(server).getInventory().clearContent();
        });
    }

    /** Used to kick the player with a ConcurrentModificationException */
    private static void testEncodingDuringUnlock(MinecraftServer server)
    {
        List<Identifier> ids = BackpackManager.instance().getBackpacks().stream().map(Backpack::getId).toList();
        for(int i = 0; i < 2000; i++)
        {
            UnlockTracker tracker = new UnlockTracker();
            CompletableFuture<Void> network = CompletableFuture.runAsync(() -> {
                for(int j = 0; j < 20; j++)
                {
                    RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
                    UnlockTracker.STREAM_CODEC.encode(buf, tracker);
                    UnlockTracker.STREAM_CODEC.decode(buf);
                    check(!buf.isReadable(), "the size of the encoded progress");
                }
            });
            ids.forEach(tracker::unlockBackpack);
            network.join();
        }
    }

    private static Set<String> unlocked(MinecraftServer server)
    {
        Set<String> names = new HashSet<>();
        UnlockManager.getTracker(player(server)).orElseThrow().getUnlockedBackpacks().forEach(id -> names.add(id.getPath()));
        return names;
    }

    private static void mine(ServerPlayer player, Block block, int count)
    {
        BlockPos pos = player.blockPosition().offset(2, 0, 0);
        for(int i = 0; i < count; i++)
        {
            player.level().setBlockAndUpdate(pos, block.defaultBlockState());
            player.gameMode.destroyAndAck(pos, 0, "test");
            check(player.level().isEmptyBlock(pos), "mining " + block);
        }
    }

    private static void breed(ServerPlayer player, EntityType<? extends Animal> type)
    {
        CriteriaTriggers.BRED_ANIMALS.trigger(player, create(player, type), create(player, type), null);
    }

    /** The same steps as the server does when it receives an interaction */
    private static void interact(ServerPlayer player, EntityType<?> type, Item item)
    {
        Entity entity = create(player, type);
        ItemStack stack = new ItemStack(item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        ItemStack before = stack.copy();
        if(player.interactOn(entity, InteractionHand.MAIN_HAND, entity.position()).consumesAction())
            CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(player, before, entity);
    }

    private static <T extends Entity> T create(ServerPlayer player, EntityType<T> type)
    {
        T entity = type.create(player.level(), EntitySpawnReason.COMMAND);
        entity.snapTo(player.getX(), player.getY(), player.getZ(), 0F, 0F);
        return entity;
    }

    private static void resetBackpack(MinecraftServer server)
    {
        ServerPlayer player = player(server);
        ItemStack backpack = BackpackHelper.getBackpackStack(player, 0);
        UnlockableSlots slots = new UnlockableSlots(inventory(player).getContainerSize());
        backpack.set(ModDataComponents.UNLOCKABLE_SLOTS, slots.unlockSlots(IntStream.range(0, slots.getMaxSlots()).boxed().toList()));
        backpack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, new UnlockableSlots(3).unlockSlots(List.of(0, 1, 2)));
        Augments.set(backpack, new Augments(new FunnellingAugment(ItemCollection.EMPTY, FunnellingAugment.Mode.DISALLOW), true,
                new LootboundAugment(true, true), true, EmptyAugment.INSTANCE, true, EmptyAugment.INSTANCE, true));
        inventory(player).clearContent();
    }

    private static BackpackInventory inventory(ServerPlayer player)
    {
        return ((BackpackedInventoryAccess) player).ko_backpacked$GetBackpackInventory(0);
    }

    private static int countInBackpack(ServerPlayer player, Item item)
    {
        return inventory(player).countItem(item);
    }

    private static List<ItemEntity> itemsOnGround(ServerPlayer player)
    {
        return player.level().getEntities(EntityTypes.ITEM, player.getBoundingBox().inflate(32), entity -> true);
    }

    private static ItemEntity dropAtPlayer(ServerPlayer player, ItemStack stack)
    {
        ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack, 0, 0, 0);
        entity.setNoPickUpDelay();
        player.level().addFreshEntity(entity);
        return entity;
    }

    private static double averageTickMillis(ClientGameTestContext context, TestSingleplayerContext world)
    {
        return world.getServer().computeOnServer(server -> server.getAverageTickTimeNanos() / 1_000_000.0);
    }

    private static ServerPlayer player(MinecraftServer server)
    {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void check(boolean condition, String subject)
    {
        if(!condition)
            throw new AssertionError("Failed: " + subject);
    }
}
