package com.chinaex123.teleport_anchor.common.block;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.common.blockentity.AnchorBlockEntity;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.common.init.TAParticles;
import com.chinaex123.teleport_anchor.common.menu.AnchorMenu;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AnchorBlock extends BaseEntityBlock {
    private static final MapCodec<AnchorBlock> CLOSED_CODEC = simpleCodec(properties -> new AnchorBlock(false, properties));
    private static final MapCodec<AnchorBlock> OPEN_CODEC = simpleCodec(properties -> new AnchorBlock(true, properties));
    public static final BooleanProperty ACTIVATING = BooleanProperty.create("activating");
    private static final BooleanProperty LARGE = BooleanProperty.create("large");
    public static final int FOOTPRINT_SIZE = 2;
    public static final int HEIGHT = 4;
    public static final float MODEL_SCALE = 2.1F;
    static final int ACTIVATION_TICKS = 32;

    private static final VoxelShape BASE = Shapes.or(Block.box(1, 0, 2, 15, 2, 14),
            Block.box(2, 0, 1, 14, 2, 15), Block.box(3, 2, 3, 13, 3, 13));
    private static final VoxelShape CLOSED_OUTLINE = Shapes.or(BASE, Block.box(4.5, 3, 4.5, 11.5, 16, 11.5));
    private static final VoxelShape OPEN_OUTLINE = Shapes.or(BASE, Block.box(4.5, 4.5, 4.5, 11.5, 16, 11.5));

    private final boolean open;

    public AnchorBlock(boolean open, Properties properties) {
        super(properties);
        this.open = open;
        registerDefaultState(stateDefinition.any().setValue(ACTIVATING, false).setValue(LARGE, false));
    }

    @Override
    protected MapCodec<AnchorBlock> codec() {
        return open ? OPEN_CODEC : CLOSED_CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATING, LARGE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return largeState();
    }

    public BlockState largeState() {
        return defaultBlockState().setValue(LARGE, true);
    }

    public static boolean isLarge(BlockState state) {
        return state.getBlock() instanceof AnchorBlock && state.getValue(LARGE);
    }

    static boolean isRaised(BlockState state) {
        return state.getBlock() instanceof AnchorBlock anchor && (anchor.open || state.getValue(ACTIVATING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnchorBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (isLarge(state)) {
            return AnchorPartBlock.outline(0, isRaised(state));
        }
        return open ? OPEN_OUTLINE : CLOSED_OUTLINE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (open) {
                AnchorMenu.open(serverPlayer, pos, 0);
            } else if (!state.getValue(ACTIVATING) && level.setBlock(pos, state.setValue(ACTIVATING, true), UPDATE_ALL)) {
                serverLevel.scheduleTick(pos, this, ACTIVATION_TICKS);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .9F, .8F);
                double center = isLarge(state) ? 1 : .5;
                double scale = isLarge(state) ? MODEL_SCALE : 1;
                serverLevel.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + center, pos.getY() + .85 * scale,
                        pos.getZ() + center, 14, .22 * scale, .42 * scale, .22 * scale, .015);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (open || !state.getValue(ACTIVATING)) {
            return;
        }
        BlockState activated = TABlocks.ANCHOR_OPEN.get().defaultBlockState().setValue(LARGE, isLarge(state));
        if (level.setBlock(pos, activated, UPDATE_ALL)) {
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.15F);
            double center = isLarge(state) ? 1 : .5;
            double scale = isLarge(state) ? MODEL_SCALE : 1;
            level.sendParticles(TAParticles.ACTIVATION_RING.get(), pos.getX() + center,
                    pos.getY() + .22 * scale, pos.getZ() + center, 0, scale / MODEL_SCALE, 0, 0, 1);
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + center, pos.getY() + scale,
                    pos.getZ() + center, 27, .26 * scale, .48 * scale, .26 * scale, .035);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        super.onPlace(state, level, pos, previous, moved);
        if (!previous.is(this) && level instanceof ServerLevel serverLevel) {
            AnchorIndex.get(serverLevel.getServer()).set(new AnchorAddress(level.dimension(), pos), open);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (level instanceof ServerLevel serverLevel) {
            if (!(replacement.getBlock() instanceof AnchorBlock)) {
                AnchorIndex.get(serverLevel.getServer()).remove(new AnchorAddress(level.dimension(), pos));
            }
            if (!level.restoringBlockSnapshots && isLarge(state) && !isLarge(replacement)) {
                AnchorPartBlock.removeParts(serverLevel, pos);
            }
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
