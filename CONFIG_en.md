# Teleport Anchor Configuration

The configuration is read by the server. In the current development environment, the file is `run/config/teleport_anchor-server.toml`. Cross-dimension permission and fixed costs are under `["Teleport settings"]`, while automatic costs are under `["Teleport settings"."Automatically calculate the teleport cost"]`.

- `allowCrossDimension` — Default: `true`. Whether to allow travel between dimensions.
- `automaticCalculation` — Default: `true`. Enables automatic cost calculation; set to `false` to use fixed costs.
- `automaticCostUsesPoints` — Default: `false`. The unit for automatic costs: `true` uses XP points, and `false` uses XP levels.
- `blocksPerCost` — Default: `1000`. The distance per cost increment for same-dimension travel beyond the first 1000 free blocks. Must be greater than 0.
- `automaticCost` — Default: `1`. XP points or levels charged per same-dimension cost increment. Set to 0 for free travel.
- `crossDimensionCost` — Default: `3`. The cost per cross-dimension teleport in automatic mode. Uses the automatic cost unit and replaces the distance-based cost.
- `experiencePoints` — Default: `100`. Fixed XP points charged per teleport when automatic calculation is disabled.
- `experienceLevels` — Default: `0`. Fixed XP levels charged per teleport when automatic calculation is disabled.

Same-dimension distance is the three-dimensional straight-line distance from the player's block coordinates to the destination anchor. The first 1000 blocks are free. Only the excess distance is divided by `blocksPerCost` and rounded up to determine the number of cost increments. With the default settings, 0–1000 blocks are free, over 1000 and up to 2000 blocks cost 1 level, and over 2000 and up to 3000 blocks cost 2 levels. The free distance is fixed at 1000 blocks; changing `blocksPerCost` only changes the cost increments beyond that distance. Cross-dimension travel costs a fixed 3 levels, with no additional distance-based cost.

After you select a destination in the GUI, it displays the cost calculated by the server. You cannot teleport without enough XP. XP is charged only after a successful teleport.

## Default Automatic Calculation

```toml
["Teleport settings"]
allowCrossDimension = true
experiencePoints = 100
experienceLevels = 0

["Teleport settings"."Automatically calculate the teleport cost"]
automaticCalculation = true
automaticCostUsesPoints = false
blocksPerCost = 1000
automaticCost = 1
crossDimensionCost = 3
```

The fixed XP points and levels are retained here but are not charged in automatic mode. To charge XP points automatically, change `automaticCostUsesPoints` to `true`.

## Fixed Cost of 100 XP Points per Teleport

```toml
["Teleport settings"]
allowCrossDimension = true
experiencePoints = 100
experienceLevels = 0

["Teleport settings"."Automatically calculate the teleport cost"]
automaticCalculation = false
automaticCostUsesPoints = false
blocksPerCost = 1000
automaticCost = 1
crossDimensionCost = 3
```

No additional XP consumption toggle is required. Both same-dimension and cross-dimension travel cost only 100 XP points. Travel is free when both fixed XP points and fixed XP levels are set to 0. When both are greater than 0, levels are deducted first, followed by XP points from the remaining XP.

The old `consumeExperiencePoints` and `consumeExperienceLevels` options have been removed. Existing `experiencePoints`, `experienceLevels`, and cross-dimension permission settings are retained, and missing new settings are filled in with their defaults. After updating, check `automaticCalculation`: set it to `false` if you want fixed costs.

## Natural Anchor Generation

Natural generation uses a separate `["Anchor generation"]` section:

- `minimumDistance` — Default: `1000`. Range: `1`–`2147483647`. A generated anchor must be at least this horizontal straight-line distance from every existing anchor in the same dimension, including player-placed and activated anchors.
- `generationChance` — Default: `0.05`. Range: `0`–`1`. Each newly generated Overworld chunk gets one probability check. A value of `0.05` gives a `5%` chance to attempt generation; set it to `0` to disable natural generation.

After the probability check passes, the minimum distance and terrain requirements must still be met. The `5%` value is the chance to attempt generation and does not guarantee one anchor per 20 chunks. An anchor generates only on the surface with a full `2×2×4` space and `2×2` solid support below, and starts inactive. Natural generation occurs only in newly generated chunks; existing chunks are not retroactively populated.

```toml
["Anchor generation"]
minimumDistance = 1000
generationChance = 0.05
```
