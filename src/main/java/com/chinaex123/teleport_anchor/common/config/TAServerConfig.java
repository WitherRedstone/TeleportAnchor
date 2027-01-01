package com.chinaex123.teleport_anchor.common.config;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.TeleportRules;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TAServerConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ALLOW_CROSS_DIMENSION;
    public static final ModConfigSpec.BooleanValue AUTOMATIC_CALCULATION;
    public static final ModConfigSpec.BooleanValue AUTOMATIC_COST_USES_POINTS;
    public static final ModConfigSpec.IntValue BLOCKS_PER_COST;
    public static final ModConfigSpec.IntValue AUTOMATIC_COST;
    public static final ModConfigSpec.IntValue CROSS_DIMENSION_COST;
    public static final ModConfigSpec.IntValue EXPERIENCE_POINTS;
    public static final ModConfigSpec.IntValue EXPERIENCE_LEVELS;
    public static final ModConfigSpec.IntValue GENERATION_MIN_DISTANCE;
    public static final ModConfigSpec.DoubleValue GENERATION_CHANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("传送设置").push("Teleport settings");
        ALLOW_CROSS_DIMENSION = builder
                .comment("是否允许跨维度传送。")
                .comment("Allow teleporting between dimensions.")
                .define("allowCrossDimension", true);

        AUTOMATIC_CALCULATION = builder
                .comment("是否自动计算传送消耗。开启时使用距离和跨维度费用；关闭时使用下面的固定费用。")
                .comment("Calculate travel costs automatically; false uses the fixed costs below.")
                .define("automaticCalculation", true);
        AUTOMATIC_COST_USES_POINTS = builder
                .comment("自动计算的费用单位：true 为原始经验值，false 为经验等级。对同维度和跨维度费用均生效。")
                .comment("Automatic cost unit: true = XP points, false = XP levels, for both travel types.")
                .define("automaticCostUsesPoints", false);
        BLOCKS_PER_COST = builder
                .comment("自动计算时，同维度前 1000 格免费，超出部分每多少格收取一档费用。按玩家方块坐标到目标锚点的三维直线距离计算。",
                        "仅对超出部分向上取整。例如默认 1000 格：0~1000 格免费，超过 1000~2000 格收 1 档，超过 2000~3000 格收 2 档。")
                .comment("Blocks per automatic same-dimension cost unit after the first 1000 free blocks; round up only the excess distance.")
                .defineInRange("blocksPerCost", 1000, 1, Integer.MAX_VALUE);
        AUTOMATIC_COST = builder
                .comment("自动计算时，同维度每档扣除的经验值或经验等级，单位由 automaticCostUsesPoints 决定。")
                .comment("Points or levels charged per same-dimension distance unit. Zero makes this travel free.")
                .defineInRange("automaticCost", 1, 0, Integer.MAX_VALUE);
        CROSS_DIMENSION_COST = builder
                .comment("自动计算时，跨维度每次传送扣除的经验值或经验等级，不按坐标距离计算，也不叠加同维度费用。")
                .comment("Automatic cost per cross-dimension teleport, using the same selected XP unit; replaces distance cost.")
                .defineInRange("crossDimensionCost", 3, 0, Integer.MAX_VALUE);

        EXPERIENCE_POINTS = builder
                .comment("关闭 [automaticCalculation] 时，每次成功传送扣除的固定原始经验值，0 为不扣除。无需其他开关。")
                .comment("Fixed XP points per successful teleport when [automaticCalculation] is false.")
                .defineInRange("experiencePoints", 100, 0, Integer.MAX_VALUE);
        EXPERIENCE_LEVELS = builder
                .comment("关闭 [automaticCalculation] 时，每次成功传送扣除的固定经验等级，0 为不扣除。",
                        "固定经验值和固定等级可以同时生效：先扣等级，再扣经验值。只有成功传送才扣费。")
                .comment("Fixed XP levels when [automaticCalculation] is false. Both fixed costs apply, levels first.")
                .defineInRange("experienceLevels", 0, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("锚点自然生成设置").push("Anchor generation");
        GENERATION_MIN_DISTANCE = builder
                .comment("自然生成锚点与同维度所有已有锚点的最小水平直线距离，包含玩家放置和已激活的锚点，必须大于 0。")
                .comment("Minimum horizontal straight-line distance from every existing anchor in the same dimension, including player-placed and activated anchors. Must be greater than 0.")
                .defineInRange("minimumDistance", 1000, 1, Integer.MAX_VALUE);
        GENERATION_CHANCE = builder
                .comment("主世界每个新生成区块只进行一次概率判定：默认 0.05 表示 5% 的生成尝试概率，0 为关闭。",
                        "仅在地表有完整的 2×2×4 空间且下方有 2×2 坚实支撑时生成未激活锚点；不会补生成旧区块。")
                .comment("One probability check per newly generated Overworld chunk: 0.05 means a 5% chance to attempt generation; 0 disables it.",
                        "Generates an inactive anchor only on the surface with a full 2x2x4 space and 2x2 solid support below. Existing chunks are not retroactively populated.")
                .defineInRange("generationChance", 0.05D, 0.0D, 1.0D);
        builder.pop();

        SPEC = builder.build();
    }

    public static TeleportRules rules() {
        return new TeleportRules(EXPERIENCE_POINTS.get(), EXPERIENCE_LEVELS.get(), ALLOW_CROSS_DIMENSION.get(),
                AUTOMATIC_CALCULATION.get(), AUTOMATIC_COST_USES_POINTS.get(), BLOCKS_PER_COST.get(),
                AUTOMATIC_COST.get(), CROSS_DIMENSION_COST.get());
    }

    public static TeleportRules rules(ServerPlayer player, AnchorAddress destination) {
        boolean crossDimension = !player.level().dimension().equals(destination.dimension());
        double distance = crossDimension ? 0 : Math.sqrt(player.blockPosition().distSqr(destination.pos()));
        return rules().costFor(distance, crossDimension);
    }

    private TAServerConfig() {
    }
}
