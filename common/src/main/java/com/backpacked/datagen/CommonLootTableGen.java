// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.datagen;

import com.backpacked.core.ModBlocks;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class CommonLootTableGen
{
    public static void generate(Consumer<Block> dropSelf)
    {
        dropSelf.accept(ModBlocks.OAK_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.SPRUCE_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.BIRCH_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.JUNGLE_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.DARK_OAK_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.ACACIA_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.CRIMSON_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.WARPED_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.CHERRY_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.PALE_OAK_BACKPACK_SHELF);
        dropSelf.accept(ModBlocks.BACKPACK_DOCK);
    }
}
