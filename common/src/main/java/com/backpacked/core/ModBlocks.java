// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.block.BackpackDockBlock;
import com.backpacked.block.ShelfBlock;
import com.backpacked.util.Utils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Function;

public final class ModBlocks
{
    public static final Block OAK_BACKPACK_SHELF = register("oak_backpack_shelf", ShelfBlock::new, Blocks.OAK_PLANKS);
    public static final Block SPRUCE_BACKPACK_SHELF = register("spruce_backpack_shelf", ShelfBlock::new, Blocks.SPRUCE_PLANKS);
    public static final Block BIRCH_BACKPACK_SHELF = register("birch_backpack_shelf", ShelfBlock::new, Blocks.BIRCH_PLANKS);
    public static final Block JUNGLE_BACKPACK_SHELF = register("jungle_backpack_shelf", ShelfBlock::new, Blocks.JUNGLE_PLANKS);
    public static final Block DARK_OAK_BACKPACK_SHELF = register("dark_oak_backpack_shelf", ShelfBlock::new, Blocks.DARK_OAK_PLANKS);
    public static final Block ACACIA_BACKPACK_SHELF = register("acacia_backpack_shelf", ShelfBlock::new, Blocks.ACACIA_PLANKS);
    public static final Block CRIMSON_BACKPACK_SHELF = register("crimson_backpack_shelf", ShelfBlock::new, Blocks.CRIMSON_PLANKS);
    public static final Block WARPED_BACKPACK_SHELF = register("warped_backpack_shelf", ShelfBlock::new, Blocks.WARPED_PLANKS);
    public static final Block CHERRY_BACKPACK_SHELF = register("cherry_backpack_shelf", ShelfBlock::new, Blocks.CHERRY_PLANKS);
    public static final Block PALE_OAK_BACKPACK_SHELF = register("pale_oak_backpack_shelf", ShelfBlock::new, Blocks.PALE_OAK_PLANKS);
    public static final Block BACKPACK_DOCK = register("backpack_dock", BackpackDockBlock::new, Blocks.OAK_PLANKS);

    public static void init() {}

    private static Block register(String name, Function<Block.Properties, Block> factory, Block base)
    {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Utils.id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(Block.Properties.ofFullCopy(base).setId(key)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
        Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
        return block;
    }
}
