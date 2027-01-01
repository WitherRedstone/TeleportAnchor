package com.chinaex123.teleport_anchor.api;

public record TeleportRules(int experiencePoints, int experienceLevels, boolean allowCrossDimension,
                            boolean automaticCalculation, boolean automaticCostUsesPoints, int blocksPerCost,
                            int automaticCost, int crossDimensionCost) {
    public TeleportRules(int experiencePoints, int experienceLevels, boolean allowCrossDimension) {
        this(experiencePoints, experienceLevels, allowCrossDimension, false, true, 1000, 0, 0);
    }

    public TeleportRules {
        if (experiencePoints < 0 || experienceLevels < 0 || blocksPerCost < 1
                || automaticCost < 0 || crossDimensionCost < 0) {
            throw new IllegalArgumentException("Experience costs must be nonnegative and blocksPerCost must be positive");
        }
    }

    public TeleportRules costFor(double distance, boolean crossDimension) {
        if (!automaticCalculation) {
            return this;
        }
        int cost;
        if (crossDimension) {
            cost = crossDimensionCost;
        } else {
            if (!Double.isFinite(distance) || distance < 0) {
                throw new IllegalArgumentException("Distance must be finite and nonnegative");
            }
            double chargeableDistance = Math.max(0, distance - 1000);
            double units = Math.ceil(chargeableDistance / blocksPerCost);
            cost = (int) Math.min(Integer.MAX_VALUE, units * automaticCost);
        }
        return new TeleportRules(automaticCostUsesPoints ? cost : 0,
                automaticCostUsesPoints ? 0 : cost, allowCrossDimension);
    }
}
