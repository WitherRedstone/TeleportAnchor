package com.chinaex123.teleport_anchor.common.worldgen;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.common.block.AnchorBlock;
import com.chinaex123.teleport_anchor.common.block.AnchorPartBlock;
import com.chinaex123.teleport_anchor.common.config.TAServerConfig;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@EventBusSubscriber(modid = TeleportAnchor.MODID)
public final class AnchorGeneration {
    private static final int GENERATION_SALT = 0x54414E43;
    private static final int CHUNKS_PER_TICK = 64;
    private static final Map<MinecraftServer, Queue<ChunkPos>> PENDING = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.isNewChunk() && event.getLevel() instanceof ServerLevel level
                && level.dimension().equals(Level.OVERWORLD)) {
            PENDING.computeIfAbsent(level.getServer(), server -> new ConcurrentLinkedQueue<>())
                    .add(event.getChunk().getPos());
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension().equals(Level.OVERWORLD)) {
            Queue<ChunkPos> pending = PENDING.get(level.getServer());
            if (pending != null) {
                pending.remove(event.getChunk().getPos());
            }
        }
    }

    @SubscribeEvent
    public static void generatePending(ServerTickEvent.Post event) {
        Queue<ChunkPos> pending = PENDING.get(event.getServer());
        if (pending == null) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        int remaining = Math.min(CHUNKS_PER_TICK, pending.size());
        while (remaining-- > 0) {
            ChunkPos pos = pending.poll();
            if (pos == null) {
                break;
            }
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
            if (chunk == null) {
                // Only wait while a FULL ticket still exists; downgraded chunks may never fire Unload.
                if (level.getChunkSource().hasChunk(pos.x, pos.z)) {
                    pending.add(pos);
                }
            } else {
                tryGenerate(level, chunk);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.remove(event.getServer());
    }

    static boolean tryGenerate(ServerLevel level, LevelChunk chunk) {
        double chance = TAServerConfig.GENERATION_CHANCE.get();
        if (!level.dimension().equals(Level.OVERWORLD) || chance <= 0) {
            return false;
        }
        ChunkPos chunkPos = chunk.getPos();
        WorldgenRandom random = new WorldgenRandom(RandomSource.create(0));
        random.setLargeFeatureWithSalt(level.getSeed(), chunkPos.x, chunkPos.z, GENERATION_SALT);
        if (random.nextDouble() >= chance) {
            return false;
        }

        int positionsPerAxis = 16 - AnchorBlock.FOOTPRINT_SIZE - 1;
        int x = chunkPos.getMinBlockX() + 1 + random.nextInt(positionsPerAxis);
        int z = chunkPos.getMinBlockZ() + 1 + random.nextInt(positionsPerAxis);
        int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1;
        return placeIfPossible(level, new BlockPos(x, y, z));
    }

    static boolean placeIfPossible(ServerLevel level, BlockPos pos) {
        if (!level.dimension().equals(Level.OVERWORLD)
                || (pos.getX() & 15) + AnchorBlock.FOOTPRINT_SIZE > 16
                || (pos.getZ() & 15) + AnchorBlock.FOOTPRINT_SIZE > 16
                || level.isOutsideBuildHeight(pos.below())
                || level.isOutsideBuildHeight(pos.above(AnchorBlock.HEIGHT - 1))) {
            return false;
        }
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null || AnchorIndex.get(level.getServer()).hasAnchorWithin(level.dimension(), pos,
                TAServerConfig.GENERATION_MIN_DISTANCE.get())) {
            return false;
        }

        for (int x = 0; x < AnchorBlock.FOOTPRINT_SIZE; x++) {
            for (int z = 0; z < AnchorBlock.FOOTPRINT_SIZE; z++) {
                BlockPos ground = pos.offset(x, -1, z);
                BlockState support = chunk.getBlockState(ground);
                if (chunk.getHeight(Heightmap.Types.WORLD_SURFACE, ground.getX(), ground.getZ()) != ground.getY()
                        || support.is(BlockTags.LEAVES) || !support.getFluidState().isEmpty()
                        || !support.isFaceSturdy(level, ground, Direction.UP)) {
                    return false;
                }
            }
        }

        BlockState anchorState = TABlocks.ANCHOR_CLOSED.get().largeState();
        for (int index = 0; index < AnchorPartBlock.CELL_COUNT; index++) {
            BlockPos cell = AnchorPartBlock.partPosition(pos, index);
            BlockState state = index == 0 ? anchorState : AnchorPartBlock.partState(index);
            if (!level.getWorldBorder().isWithinBounds(cell) || !chunk.getBlockState(cell).isAir()
                    || !level.isUnobstructed(state, cell, CollisionContext.empty())) {
                return false;
            }
        }

        if (!level.setBlock(pos, anchorState, Block.UPDATE_ALL)) {
            return false;
        }
        for (int index = 1; index < AnchorPartBlock.CELL_COUNT; index++) {
            BlockPos part = AnchorPartBlock.partPosition(pos, index);
            if (!level.isEmptyBlock(part) || !level.setBlock(part, AnchorPartBlock.partState(index), Block.UPDATE_ALL)) {
                if (level.getBlockState(pos).is(TABlocks.ANCHOR_CLOSED.get())) {
                    level.removeBlock(pos, false);
                }
                AnchorPartBlock.removeParts(level, pos);
                return false;
            }
        }
        return true;
    }
}
