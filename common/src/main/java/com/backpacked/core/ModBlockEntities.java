// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.blockentity.BackpackDockBlockEntity;
import com.backpacked.blockentity.ShelfBlockEntity;
import com.backpacked.platform.Services;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities
{
    public static final BlockEntityType<ShelfBlockEntity> BACKPACK_SHELF = register("shelf", Services.BACKPACK::createShelfBlockEntityType,
            ModBlocks.OAK_BACKPACK_SHELF,
            ModBlocks.SPRUCE_BACKPACK_SHELF,
            ModBlocks.BIRCH_BACKPACK_SHELF,
            ModBlocks.JUNGLE_BACKPACK_SHELF,
            ModBlocks.DARK_OAK_BACKPACK_SHELF,
            ModBlocks.ACACIA_BACKPACK_SHELF,
            ModBlocks.CRIMSON_BACKPACK_SHELF,
            ModBlocks.WARPED_BACKPACK_SHELF,
            ModBlocks.CHERRY_BACKPACK_SHELF,
            ModBlocks.PALE_OAK_BACKPACK_SHELF
    );
    public static final BlockEntityType<BackpackDockBlockEntity> BACKPACK_DOCK = register("backpack_dock", BackpackDockBlockEntity::new,
            ModBlocks.BACKPACK_DOCK
    );

    public static void init() {}

    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Block... blocks)
    {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Utils.id(name), FabricBlockEntityTypeBuilder.create(factory, blocks).build());
    }
}
