package com.chinaex123.teleport_anchor.common.util;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.TeleportResult;
import com.chinaex123.teleport_anchor.common.config.TAServerConfig;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

final class AnchorTravel {

    static TeleportResult teleport(ServerPlayer player, AnchorAddress destination) {
        ServerLevel departure = player.serverLevel();
        ServerLevel arrival = departure.getServer().getLevel(destination.dimension());
        AnchorIndex index = AnchorIndex.get(departure.getServer());
        BlockPos anchor = destination.pos();
        if (arrival == null || !index.isActive(destination) || !arrival.getWorldBorder().isWithinBounds(anchor)) {
            return TeleportResult.UNAVAILABLE;
        }
        var rules = TAServerConfig.rules();
        if (departure != arrival && !rules.allowCrossDimension()) {
            return TeleportResult.CROSS_DIMENSION;
        }
        if (!player.isAlive() || player.isSleeping()) {
            return TeleportResult.CANCELLED;
        }

        int levels = rules.experienceLevels();
        int points = rules.experiencePoints();
        if (player.experienceLevel < levels) {
            return TeleportResult.NOT_ENOUGH_LEVELS;
        }
        ExperienceBalance balance = ExperienceBalance.afterCost(player, levels, points);
        if (balance == null) {
            return TeleportResult.NOT_ENOUGH_POINTS;
        }

        BlockState state = arrival.getBlockState(anchor);
        if (!state.is(TABlocks.ANCHOR_OPEN.get())) {
            if (state.is(TABlocks.ANCHOR_CLOSED.get())) {
                index.set(destination, false);
            } else {
                index.remove(destination);
            }
            return TeleportResult.UNAVAILABLE;
        }
        Vec3 landing = findLanding(arrival, anchor, player);
        if (landing == null) {
            return TeleportResult.UNSAFE;
        }

        Vec3 origin = player.position();
        if (!player.teleportTo(arrival, landing.x, landing.y, landing.z, Set.of(), player.getYRot(), player.getXRot())) {
            return TeleportResult.CANCELLED;
        }
        if (levels != 0 || points != 0) {
            balance.apply(player);
        }
        player.closeContainer();
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();

        departure.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y + .9, origin.z, 16, .25, .44, .25, .035);
        arrival.sendParticles(ParticleTypes.END_ROD, landing.x, landing.y + .9, landing.z, 23, .3, .48, .3, .04);
        arrival.playSound(null, anchor, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .9F, 1.3F);
        return TeleportResult.SUCCESS;
    }

    private record ExperienceBalance(int level, float progress, int total) {
        static ExperienceBalance afterCost(ServerPlayer player, int levels, int points) {
            int level = player.experienceLevel - levels;
            long capacity = pointsForNextLevel(level);
            float progress = player.experienceProgress;
            long remaining = Math.min(capacity - 1, Math.round(progress * (double) capacity)) - points;
            while (remaining < 0 && level > 0) {
                capacity = pointsForNextLevel(--level);
                remaining += capacity;
            }
            if (remaining < 0) {
                return null;
            }
            if (points != 0) {
                progress = Math.min(Math.nextDown(1F), (float) ((double) remaining / capacity));
            }
            int total = level >= 32768 ? Integer.MAX_VALUE
                    : (int) Math.min(Integer.MAX_VALUE, pointsAtLevel(level) + remaining);
            return new ExperienceBalance(level, progress, total);
        }

        void apply(ServerPlayer player) {
            player.setExperienceLevels(level);
            player.experienceProgress = progress;
            player.totalExperience = total;
        }

        private static long pointsForNextLevel(int level) {
            if (level >= 30) {
                return 9L * level - 158;
            }
            return level >= 15 ? 5L * level - 38 : 2L * level + 7;
        }

        private static long pointsAtLevel(long level) {
            if (level >= 32) {
                return (9 * level * level - 325 * level + 4440) / 2;
            }
            return level >= 17 ? (5 * level * level - 81 * level + 720) / 2 : level * (level + 6);
        }
    }

    private static Vec3 findLanding(ServerLevel level, BlockPos anchor, ServerPlayer player) {
        for (BlockPos feet : BlockPos.withinManhattan(anchor, 3, 2, 3)) {
            if (feet.equals(anchor) || level.isOutsideBuildHeight(feet) || level.isOutsideBuildHeight(feet.above())) {
                continue;
            }
            BlockPos floor = feet.below();
            BlockState support = level.getBlockState(floor);
            if (!support.isFaceSturdy(level, floor, Direction.UP) || support.is(Blocks.MAGMA_BLOCK)) {
                continue;
            }
            if (!isClear(level, feet) || !isClear(level, feet.above())) {
                continue;
            }
            Vec3 center = Vec3.atBottomCenterOf(feet);
            AABB body = player.getDimensions(Pose.STANDING).makeBoundingBox(center);
            if (level.getWorldBorder().isWithinBounds(body) && level.noCollision(player, body)) {
                return center;
            }
        }
        return null;
    }

    private static boolean isClear(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty()
                && !state.is(Blocks.FIRE) && !state.is(Blocks.SOUL_FIRE)
                && !state.is(Blocks.POWDER_SNOW) && !state.is(Blocks.WITHER_ROSE)
                && !state.is(Blocks.SWEET_BERRY_BUSH);
    }
}
