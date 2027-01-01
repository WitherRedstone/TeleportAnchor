package com.chinaex123.teleport_anchor.common.config;

import com.chinaex123.teleport_anchor.api.TeleportRules;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TAServerConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue CONSUME_EXPERIENCE_POINTS;
    public static final ModConfigSpec.IntValue EXPERIENCE_POINTS;
    public static final ModConfigSpec.BooleanValue CONSUME_EXPERIENCE_LEVELS;
    public static final ModConfigSpec.IntValue EXPERIENCE_LEVELS;
    public static final ModConfigSpec.BooleanValue ALLOW_CROSS_DIMENSION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("传送设置").push("Teleport settings");
        CONSUME_EXPERIENCE_POINTS = builder
                .comment("每次成功传送扣除原始经验值。")
                .comment("Charge raw experience points for each successful teleport.")
                .define("consumeExperiencePoints", false);
        EXPERIENCE_POINTS = builder
                .comment("每次成功传送扣除的原始经验值，仅在 consumeExperiencePoints 开启时生效。")
                .comment("Raw experience points charged for each successful teleport. Only applies when consumeExperiencePoints is enabled.")
                .defineInRange("experiencePoints", 100, 0, Integer.MAX_VALUE);
        CONSUME_EXPERIENCE_LEVELS = builder
                .comment("每次成功传送扣除经验等级。")
                .comment("Charge experience levels for each successful teleport.")
                .define("consumeExperienceLevels", false);
        EXPERIENCE_LEVELS = builder
                .comment("每次成功传送扣除的经验等级，仅在 consumeExperienceLevels 开启时生效。")
                .comment("Experience levels charged for each successful teleport. Only applies when consumeExperienceLevels is enabled.")
                .defineInRange("experienceLevels", 0, 0, Integer.MAX_VALUE);
        ALLOW_CROSS_DIMENSION = builder
                .comment("允许传送到其他维度的传送锚点。")
                .comment("Allow teleporting to anchors in other dimensions.")
                .define("allowCrossDimension", true);
        builder.pop();

        SPEC = builder.build();
    }

    public static TeleportRules rules() {
        return new TeleportRules(
                CONSUME_EXPERIENCE_POINTS.get() ? EXPERIENCE_POINTS.get() : 0,
                CONSUME_EXPERIENCE_LEVELS.get() ? EXPERIENCE_LEVELS.get() : 0,
                ALLOW_CROSS_DIMENSION.get());
    }

    private TAServerConfig() {
    }
}
