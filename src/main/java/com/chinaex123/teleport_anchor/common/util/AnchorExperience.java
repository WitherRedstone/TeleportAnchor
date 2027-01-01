package com.chinaex123.teleport_anchor.common.util;

import net.minecraft.server.level.ServerPlayer;

public final class AnchorExperience {
    private AnchorExperience() {}

    public static boolean canAfford(int level, float progress, int points, int levels) {
        return afterCost(level, progress, points, levels) != null;
    }

    public static Balance afterCost(int currentLevel, float currentProgress, int points, int levels) {
        if (levels < 0 || points < 0 || currentLevel < levels || !Float.isFinite(currentProgress)
                || currentProgress < 0 || currentProgress >= 1) {
            return null;
        }
        int level = currentLevel - levels;
        long capacity = pointsForNextLevel(level);
        float progress = currentProgress;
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
        return new Balance(level, progress, total);
    }

    public record Balance(int level, float progress, int total) {
        public void apply(ServerPlayer player) {
            player.setExperienceLevels(level);
            player.experienceProgress = progress;
            player.totalExperience = total;
        }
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
