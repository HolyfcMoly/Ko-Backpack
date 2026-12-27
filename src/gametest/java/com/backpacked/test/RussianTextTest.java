package com.backpacked.test;

import com.backpacked.BackpackHelper;
import com.backpacked.client.augment.AugmentSettingsFactories;
import com.backpacked.client.gui.screen.CustomiseBackpackScreen;
import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.client.gui.screen.widget.FrameworkButton;
import com.backpacked.client.gui.screen.widget.MiniButton;
import com.backpacked.common.augment.AugmentType;
import com.backpacked.common.augment.Augments;
import com.backpacked.core.ModItems;
import com.backpacked.core.ModKeyMappings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Every text has a Russian translation, and the screenshots show whether the texts fit into the menus */
final class RussianTextTest
{
    private static final Set<String> SAME_IN_RUSSIAN = Set.of("ko_backpacked.gui.x_of_y", "key.categories.ko_backpacked");
    private static final Pattern CYRILLIC = Pattern.compile("[а-яёА-ЯЁ]");

    static void test(ClientGameTestContext context, TestSingleplayerContext world)
    {
        JsonObject english = read("en_us");
        JsonObject russian = read("ru_ru");
        for(String key : english.keySet())
        {
            check(russian.has(key), key + " is missing");
            check(SAME_IN_RUSSIAN.contains(key) || CYRILLIC.matcher(russian.get(key).getAsString()).find(), key + " is not translated");
            check(arguments(english, key) == arguments(russian, key), key + " has other arguments");
        }

        String language = context.computeOnClient(client -> client.getLanguageManager().getSelected());
        ConfigScreenTest.setLanguage(context, "ru_ru");

        context.getInput().pressKey(ModKeyMappings.KEY_MANAGEMENT);
        context.waitForScreen(BackpackManagementScreen.class);
        context.waitTicks(3);
        context.takeScreenshot("ru_management");
        context.setScreen(() -> null);

        List<AugmentType<?>> types = context.computeOnClient(client -> AugmentType.stream().<AugmentType<?>>map(type -> type).filter(AugmentSettingsFactories::hasFactory).toList());
        for(AugmentType<?> type : types)
        {
            world.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ItemStack backpack = BackpackHelper.getBackpackStack(player, 0).copy();
                Augments.set(backpack, Augments.EMPTY.setAugment(Augments.Position.FIRST, type.defaultSupplier().get()));
                BackpackHelper.setBackpackStack(player, backpack, 0);
            });
            context.waitTicks(3);
            openBackpack(context);
            BackpackGameTest.click(context, screen -> find(screen, RussianTextTest::isSettingsButton, 0));
            context.waitTicks(3);
            context.takeScreenshot("ru_augment_" + type.id().getPath());
            context.setScreen(() -> null);
        }

        openBackpack(context);
        // Tooltips: augment, sorting and all the small buttons
        hover(context, "ru_tooltip_augment", child -> child instanceof FrameworkButton button && button.getWidth() == 20, 0);
        hover(context, "ru_tooltip_sort", child -> child instanceof FrameworkButton button && button.getWidth() == 10 && button.getIcon() != null && button.getX() > Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2, 0);
        long buttons = context.computeOnClient(client -> client.gui.screen().children().stream().filter(MiniButton.class::isInstance).count());
        for(int i = 0; i < buttons; i++)
            hover(context, "ru_tooltip_" + i, MiniButton.class::isInstance, i);
        BackpackGameTest.click(context, screen -> find(screen, child -> child instanceof FrameworkButton button && button.getWidth() == 20, 0));
        context.waitTicks(3);
        context.takeScreenshot("ru_pick_augment");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        BackpackGameTest.click(context, screen -> find(screen, MiniButton.class::isInstance, 0));
        context.waitTicks(3);
        context.takeScreenshot("ru_rename");
        context.setScreen(() -> null);

        openBackpack(context);
        BackpackGameTest.click(context, screen -> find(screen, MiniButton.class::isInstance, 2));
        context.waitForScreen(CustomiseBackpackScreen.class);
        context.waitTicks(5);
        context.takeScreenshot("ru_customise");
        BackpackGameTest.click(context, screen -> find(screen, child -> child instanceof FrameworkButton button && button.getWidth() == 20, 0));
        context.waitTicks(3);
        context.takeScreenshot("ru_customise_options");
        context.setScreen(() -> null);

        ConfigScreenTest.setLanguage(context, language);
    }

    private static void openBackpack(ClientGameTestContext context)
    {
        context.getInput().pressKey(ModKeyMappings.KEY_BACKPACK);
        context.waitForScreen(BackpackScreen.class);
        context.waitTicks(3);
    }

    private static void hover(ClientGameTestContext context, String name, Predicate<GuiEventListener> filter, int index)
    {
        BackpackGameTest.moveTo(context, screen -> find(screen, filter, index), 5, 5);
        context.waitTicks(15);
        context.takeScreenshot(name);
    }

    private static Optional<? extends GuiEventListener> find(Screen screen, Predicate<GuiEventListener> filter, int index)
    {
        return screen.children().stream().filter(filter).skip(index).findFirst();
    }

    private static boolean isSettingsButton(GuiEventListener child)
    {
        return child instanceof FrameworkButton button && button.getWidth() == 10 && button.getIcon() == null;
    }

    private static int arguments(JsonObject texts, String key)
    {
        return texts.get(key).getAsString().split("%s", -1).length;
    }

    private static JsonObject read(String language)
    {
        try(var reader = new InputStreamReader(ModItems.class.getResourceAsStream("/assets/ko_backpacked/lang/" + language + ".json"), StandardCharsets.UTF_8))
        {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
        catch(IOException e)
        {
            throw new AssertionError(e);
        }
    }

    private static void check(boolean condition, String problem)
    {
        if(!condition)
            throw new AssertionError("Russian texts: " + problem);
    }
}
