// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.datagen;

import com.backpacked.core.ModBlocks;
import com.backpacked.core.ModItems;
import com.backpacked.platform.Services;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public class RecipeGen extends RecipeProvider
{
    public RecipeGen(HolderLookup.Provider provider, RecipeOutput output)
    {
        super(provider, output);
    }

    @Override
    public void buildRecipes()
    {
        this.backpack();
        this.backpackShelf(Items.OAK_LOG, Items.OAK_SLAB, ModBlocks.OAK_BACKPACK_SHELF);
        this.backpackShelf(Items.SPRUCE_LOG, Items.SPRUCE_SLAB, ModBlocks.SPRUCE_BACKPACK_SHELF);
        this.backpackShelf(Items.BIRCH_LOG, Items.BIRCH_SLAB, ModBlocks.BIRCH_BACKPACK_SHELF);
        this.backpackShelf(Items.JUNGLE_LOG, Items.JUNGLE_SLAB, ModBlocks.JUNGLE_BACKPACK_SHELF);
        this.backpackShelf(Items.DARK_OAK_LOG, Items.DARK_OAK_SLAB, ModBlocks.DARK_OAK_BACKPACK_SHELF);
        this.backpackShelf(Items.ACACIA_LOG, Items.ACACIA_SLAB, ModBlocks.ACACIA_BACKPACK_SHELF);
        this.backpackShelf(Items.CRIMSON_STEM, Items.CRIMSON_SLAB, ModBlocks.CRIMSON_BACKPACK_SHELF);
        this.backpackShelf(Items.WARPED_STEM, Items.WARPED_SLAB, ModBlocks.WARPED_BACKPACK_SHELF);
        this.backpackShelf(Items.CHERRY_LOG, Items.CHERRY_SLAB, ModBlocks.CHERRY_BACKPACK_SHELF);
        this.backpackShelf(Items.PALE_OAK_LOG, Items.PALE_OAK_SLAB, ModBlocks.PALE_OAK_BACKPACK_SHELF);
        this.backpackDock();
    }

    private void backpack()
    {
        this.shaped(RecipeCategory.TOOLS, ModItems.BACKPACK)
            .pattern("LLL")
            .pattern("III")
            .pattern("WWW")
            .define('L', Services.PLATFORM.getLeatherItemTag())
            .define('W', ItemTags.WOOL)
            .define('I', Services.PLATFORM.getIronIngotItemTag())
            .unlockedBy("has_leather", this.has(Services.PLATFORM.getLeatherItemTag()))
            .unlockedBy("has_wool", this.has(ItemTags.WOOL))
            .unlockedBy("has_iron_ingot", this.has(Services.PLATFORM.getIronIngotItemTag()))
            .save(this.output);
    }

    private void backpackShelf(ItemLike log, ItemLike slab, ItemLike craftedItem)
    {
        this.shaped(RecipeCategory.DECORATIONS, craftedItem, 4)
            .pattern("LHL")
            .pattern("S S")
            .define('L', log)
            .define('H', slab)
            .define('S', Services.PLATFORM.getWoodenRodsTag())
            .unlockedBy("has_slab", this.has(slab))
            .unlockedBy("has_stick", this.has(Items.STICK))
            .save(this.output);
    }

    private void backpackDock()
    {
        this.shaped(RecipeCategory.DECORATIONS, ModBlocks.BACKPACK_DOCK)
            .pattern("PCP")
            .pattern("CHC")
            .pattern("PCP")
            .define('P', ItemTags.PLANKS)
            .define('C', Services.PLATFORM.getCopperIngotItemTag())
            .define('H', Items.HOPPER)
            .unlockedBy("has_planks", this.has(ItemTags.PLANKS))
            .unlockedBy("has_copper_ingot", this.has(Services.PLATFORM.getCopperIngotItemTag()))
            .unlockedBy("has_hopper", this.has(Items.HOPPER))
            .save(this.output);
    }

    public static class Runner extends RecipeProvider.Runner
    {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
        {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output)
        {
            return new RecipeGen(provider, output);
        }

        @Override
        public String getName()
        {
            return "Ko-Backpacked Recipes";
        }
    }
}
