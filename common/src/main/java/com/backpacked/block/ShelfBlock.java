// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.backpacked.blockentity.ShelfBlockEntity;
import com.backpacked.core.ModBlockEntities;
import com.backpacked.item.BackpackItem;
import com.backpacked.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class ShelfBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    public static final MapCodec<ShelfBlock> CODEC = simpleCodec(ShelfBlock::new);

    private static final Map<Direction, VoxelShape> EMPTY_SHAPES = Maps.newEnumMap(ImmutableMap.of(
        Direction.NORTH, Block.box(1, 3, 6, 15, 5, 16),
        Direction.SOUTH, Block.box(1, 3, 0, 15, 5, 10),
        Direction.WEST, Block.box(6, 3, 1, 16, 5, 15),
        Direction.EAST, Block.box(0, 3, 1, 10, 5, 15))
    );

    private static final Map<Direction, VoxelShape> SHELVED_SHAPES = Maps.newEnumMap(ImmutableMap.of(
        Direction.NORTH, Block.box(1, 3, 6, 15, 15, 16),
        Direction.SOUTH, Block.box(1, 3, 0, 15, 15, 10),
        Direction.WEST, Block.box(6, 3, 1, 16, 15, 15),
        Direction.EAST, Block.box(0, 3, 1, 10, 15, 15))
    );

    public ShelfBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    protected MapCodec<ShelfBlock> codec()
    {
        return CODEC;
    }

    private boolean isInteractionTargetingShelf(BlockPos pos, BlockHitResult result)
    {
        Vec3 localHit = result.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        return localHit.y <= 0.3125;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result)
    {
        if(stack.getItem() instanceof BackpackItem)
        {
            if(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)
            {
                if(shelf.getBackpack().isEmpty())
                {
                    shelf.setBackpack(stack.copyAndClear());
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result)
    {
        if(!level.isClientSide())
        {
            if(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)
            {
                if(this.isInteractionTargetingShelf(pos, result))
                {
                    if(player instanceof ServerPlayer serverPlayer)
                    {
                        shelf.openShelfManagement(serverPlayer);
                    }
                }
                else if(!player.isCrouching() && !shelf.getBackpack().isEmpty())
                {
                    shelf.popBackpack(player);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context)
    {
        if(getter.getBlockEntity(pos) instanceof ShelfBlockEntity shelfBlockEntity)
        {
            if(!shelfBlockEntity.getBackpack().isEmpty())
            {
                return SHELVED_SHAPES.get(state.getValue(FACING));
            }
        }
        return EMPTY_SHAPES.get(state.getValue(FACING));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader reader, BlockPos pos)
    {
        Direction facing = state.getValue(FACING);
        BlockPos relativePos = pos.relative(facing.getOpposite());
        BlockState relativeState = reader.getBlockState(relativePos);
        return relativeState.isFaceSturdy(reader, relativePos, facing);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Direction clickedFace = context.getClickedFace();
        if(clickedFace.getAxis().isHorizontal())
        {
            BlockState potentialState = this.defaultBlockState().setValue(FACING, clickedFace);
            if(this.canSurvive(potentialState, context.getLevel(), context.getClickedPos()))
            {
                return potentialState;
            }
        }
        return null;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction face)
    {
        if(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)
        {
            return AbstractContainerMenu.getRedstoneSignalFromContainer(shelf.getContainer());
        }
        return 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return Services.BACKPACK.createShelfBlockEntityType(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return level.isClientSide() ? ticker(type, ModBlockEntities.BACKPACK_SHELF, ShelfBlockEntity::clientTick) : null;
    }

    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> ticker(BlockEntityType<A> givenType, BlockEntityType<E> expectedType, BlockEntityTicker<? super E> ticker)
    {
        //noinspection unchecked
        return expectedType == givenType ? (BlockEntityTicker<A>) ticker : null;
    }
}
