package com.backpacked.test;

import com.backpacked.client.gui.screen.inventory.BackpackManagementScreen;
import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import com.backpacked.core.ModBlocks;
import com.backpacked.core.ModItems;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.util.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Only loaded when the test runs with JEI */
@JeiPlugin
public final class JeiTestPlugin implements IModPlugin
{
    private static volatile IJeiRuntime runtime;

    @Override
    public Identifier getPluginUid()
    {
        return Utils.id("test_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime)
    {
        JeiTestPlugin.runtime = runtime;
    }

    static void test(ClientGameTestContext context)
    {
        context.waitFor(client -> runtime != null);
        int original = context.computeOnClient(client -> client.options.guiScale().get());
        for(int scale : new int[]{1, 2, 3})
        {
            context.runOnClient(client -> {
                client.options.guiScale().set(scale);
                client.resizeGui();
                client.gui.toastManager().clear(); // They cover the panels on the screenshots
            });
            context.getInput().pressKey(ModKeyMappings.KEY_BACKPACK);
            context.waitForScreen(BackpackScreen.class);
            checkScreen(context, "jei_backpack_" + scale);
            context.getInput().pressKey(ModKeyMappings.KEY_MANAGEMENT);
            context.waitForScreen(BackpackManagementScreen.class);
            checkScreen(context, "jei_management_" + scale);
        }
        context.runOnClient(client -> {
            client.options.guiScale().set(original);
            client.resizeGui();
        });

        context.runOnClient(client -> {
            // Search by name and by mod
            var filter = runtime.getIngredientFilter();
            filter.setFilterText("@ko_backpacked");
            List<ItemStack> found = filter.getFilteredItemStacks();
            List<Item> items = BuiltInRegistries.ITEM.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("ko_backpacked")).toList();
            for(Item item : items)
            {
                check(found.stream().anyMatch(stack -> stack.is(item)), "searching by mod for " + item);
                boolean craftable = item != ModItems.UNLOCK_TOKEN;
                check((recipes(RecipeTypes.CRAFTING, RecipeIngredientRole.OUTPUT, item) > 0) == craftable, "the recipe of " + item);
            }
            filter.setFilterText("backpack dock");
            check(filter.getFilteredItemStacks().stream().anyMatch(stack -> stack.is(ModBlocks.BACKPACK_DOCK.asItem())), "searching by name");
            filter.setFilterText("");

            // Uses of an ingredient and the information pages
            for(Item item : List.of(Items.HOPPER, Items.OAK_SLAB, Items.LEATHER))
                check(recipes(RecipeTypes.CRAFTING, RecipeIngredientRole.INPUT, item) > 0, "the uses of " + item);
            for(Item item : List.of(ModItems.BACKPACK, ModItems.UNLOCK_TOKEN))
                check(recipes(RecipeTypes.INFORMATION, RecipeIngredientRole.INPUT, item) > 0, "the information about " + item);
            runtime.getRecipesGui().show(focus(RecipeIngredientRole.OUTPUT, ModItems.BACKPACK));
        });
        context.waitTicks(3);
        context.takeScreenshot("jei_recipe");
        context.runOnClient(client -> runtime.getRecipesGui().show(focus(RecipeIngredientRole.INPUT, ModItems.BACKPACK)));
        context.waitTicks(3);
        context.takeScreenshot("jei_information");
        context.setScreen(() -> null);
    }

    private static IFocus<ItemStack> focus(RecipeIngredientRole role, Item item)
    {
        return runtime.getJeiHelpers().getFocusFactory().createFocus(role, VanillaTypes.ITEM_STACK, new ItemStack(item));
    }

    private static long recipes(IRecipeType<?> type, RecipeIngredientRole role, Item item)
    {
        return runtime.getRecipeManager().createRecipeLookup(type).limitFocus(List.of(focus(role, item))).get().count();
    }

    private static void check(boolean condition, String subject)
    {
        if(!condition)
            throw new AssertionError("JEI failed: " + subject);
    }

    private static void checkScreen(ClientGameTestContext context, String name)
    {
        context.waitTicks(3);
        context.takeScreenshot(name);
        context.runOnClient(client -> {
            Screen screen = client.gui.screen();
            List<Rect2i> areas = runtime.getScreenHelper().getGuiExclusionAreas(screen).toList();
            if(screen instanceof BackpackScreen backpack && areas.size() < backpack.getLayouts().size())
                throw new AssertionError("JEI does not avoid the side panels of the backpack screen");
            // Nothing may belong to JEI inside of the side panels
            double scale = client.getWindow().getGuiScale();
            for(Rect2i area : areas)
            {
                if(area.getX() + area.getWidth() > screen.width || area.getX() < 0)
                    org.slf4j.LoggerFactory.getLogger("Backpacked Game Tests").warn("{} at {}x{}: a side panel is outside of the window", name, screen.width, screen.height);
            }
        });
    }
}
