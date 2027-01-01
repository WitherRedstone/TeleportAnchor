package com.chinaex123.teleport_anchor.common.block;

import com.chinaex123.teleport_anchor.common.init.TABlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AnchorPartBlock extends Block {
    private static final int WIDTH = AnchorBlock.FOOTPRINT_SIZE;
    private static final int LAYER_SIZE = WIDTH * WIDTH;
    public static final int CELL_COUNT = LAYER_SIZE * AnchorBlock.HEIGHT;
    private static final IntegerProperty CELL = IntegerProperty.create("cell", 1, CELL_COUNT - 1);

    private static final VoxelShape BASE = Shapes.or(
            box(1, 0, 10, 31, 2.35, 22), box(10, 0, 1, 22, 2.35, 31), box(5, 0, 5, 27, 2.35, 27),
            box(4, 2.35, 7, 28, 4.8, 25), box(7, 2.35, 4, 25, 4.8, 28), box(7, 4.8, 7, 25, 5.9, 25));
    private static final VoxelShape[] CLOSED_OUTLINES = split(Shapes.or(BASE,
            box(13, 6, 13, 19, 12, 19), box(7.5, 12, 7.5, 24.5, 34, 24.5), box(5, 34, 5, 27, 53, 27)));
    private static final VoxelShape[] RAISED_OUTLINES = split(Shapes.or(BASE,
            box(13, 11, 13, 19, 20, 19), box(7.5, 18, 7.5, 24.5, 42, 24.5), box(5, 40, 5, 27, 63.5, 27)));

    public AnchorPartBlock(Properties properties) {
        super(properties.dynamicShape());
        registerDefaultState(stateDefinition.any().setValue(CELL, 1));
    }

    public static BlockPos partPosition(BlockPos anchor, int index) {
        return anchor.offset(offset(index));
    }

    public static BlockState partState(int index) {
        return TABlocks.ANCHOR_PART.get().defaultBlockState().setValue(CELL, index);
    }

    public static void removeParts(Level level, BlockPos anchor) {
        for (int index = 1; index < CELL_COUNT; index++) {
            BlockPos part = partPosition(anchor, index);
            if (level.getBlockState(part) == partState(index)) {
                level.removeBlock(part, false);
            }
        }
    }

    static VoxelShape outline(int index, boolean raised) {
        return (raised ? RAISED_OUTLINES : CLOSED_OUTLINES)[index];
    }

    private static BlockPos offset(int index) {
        return new BlockPos(index % WIDTH, index / LAYER_SIZE, index / WIDTH % WIDTH);
    }

    private static BlockPos anchorPosition(BlockPos part, BlockState state) {
        return part.subtract(offset(state.getValue(CELL)));
    }

    private static VoxelShape[] split(VoxelShape shape) {
        VoxelShape[] cells = new VoxelShape[CELL_COUNT];
        for (int index = 0; index < CELL_COUNT; index++) {
            BlockPos offset = offset(index);
            VoxelShape cell = Shapes.block().move(offset.getX(), offset.getY(), offset.getZ());
            cells[index] = Shapes.join(shape, cell, BooleanOp.AND)
                    .move(-offset.getX(), -offset.getY(), -offset.getZ());
        }
        return cells;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CELL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockState anchor = level.getBlockState(anchorPosition(pos, state));
        return outline(state.getValue(CELL), AnchorBlock.isRaised(anchor));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        BlockPos anchorPos = anchorPosition(pos, state);
        BlockState anchor = level.getBlockState(anchorPos);
        if (AnchorBlock.isLarge(anchor)) {
            return ((AnchorBlock) anchor.getBlock()).useWithoutItem(anchor, level, anchorPos, player, hit);
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        BlockState anchor = level.getBlockState(anchorPosition(pos, state));
        return AnchorBlock.isLarge(anchor) ? new ItemStack(anchor.getBlock()) : ItemStack.EMPTY;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       boolean willHarvest, FluidState fluid) {
        if (!level.isClientSide && player != null && player.isCreative()) {
            BlockPos anchor = anchorPosition(pos, state);
            if (AnchorBlock.isLarge(level.getBlockState(anchor))) {
                return level.destroyBlock(anchor, false, player);
            }
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !level.restoringBlockSnapshots && !replacement.is(this)) {
            BlockPos anchor = anchorPosition(pos, state);
            if (AnchorBlock.isLarge(level.getBlockState(anchor))) {
                level.destroyBlock(anchor, true);
            }
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
