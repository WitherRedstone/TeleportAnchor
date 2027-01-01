# 传送锚点配置

配置由服务端读取。当前开发环境的文件是 `run/config/teleport_anchor-server.toml`。跨维度许可和固定费用放在 `["Teleport settings"]` 下，自动费用放在 `["Teleport settings"."Automatically calculate the teleport cost"]` 下。

| 选项                        | 默认值     | 作用                                |
|---------------------------|---------|-----------------------------------|
| `allowCrossDimension`     | `true`  | 是否允许跨维度传送。                        |
| `automaticCalculation`    | `true`  | 开启自动计算；设为 `false` 后使用固定费用。        |
| `automaticCostUsesPoints` | `false` | 自动费用单位：`true` 为经验值，`false` 为经验等级。 |
| `blocksPerCost`           | `1000`  | 同维度超出免费 1000 格后，每档收费的距离，必须大于 0。   |
| `automaticCost`           | `1`     | 同维度每档收取的经验值或等级，0 表示免费。            |
| `crossDimensionCost`      | `3`     | 自动模式的跨维度单次费用，沿用自动费用单位，替代距离费用。     |
| `experiencePoints`        | `100`   | 关闭自动计算后，每次传送扣除的固定经验值。             |
| `experienceLevels`        | `0`     | 关闭自动计算后，每次传送扣除的固定经验等级。            |

同维度距离按玩家方块坐标到目标锚点的三维直线距离计算，前 1000 格免费，仅对超出部分按 `blocksPerCost` 向上取整收费。默认情况下，0～1000 格免费，超过 1000～2000 格消耗 1 级，超过 2000～3000 格消耗 2 级。免费距离固定为 1000 格，修改 `blocksPerCost` 只改变超出部分的收费档位。跨维度固定消耗 3 级，不叠加距离费用。

GUI 选中目的地后显示服务端计算的费用。经验不足时不能传送；只有成功传送才扣费。

## 默认自动计算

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

这里的固定经验值和等级会保留，自动模式下不参与扣费。若想自动扣经验值，把 `automaticCostUsesPoints` 改为 `true`。

## 每次固定消耗 100 经验值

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

无需开启额外的经验消耗开关。同维度和跨维度都只扣除 100 经验值。固定经验值、固定等级均设为 0 时免费；两者都大于 0 时先扣等级，再从剩余经验中扣经验值。

旧的 `consumeExperiencePoints` 和 `consumeExperienceLevels` 已删除。旧配置中的 `experiencePoints`、`experienceLevels` 和跨维度许可会保留，缺少的新配置会补上默认值。更新后请检查 `automaticCalculation`：需要固定费用时将它设为 `false`。

## 锚点自然生成

自然生成使用独立的 `["Anchor generation"]` 配置段：

- `minimumDistance`：默认 `1000`，范围为 `1`～`2147483647`。新生成锚点与同维度所有已有锚点的水平直线距离至少达到此值，包含玩家放置和已激活的锚点。
- `generationChance`：默认 `0.05`，范围为 `0`～`1`。主世界每个新生成区块只进行一次概率判定，`0.05` 表示有 `5%` 的概率尝试生成；设为 `0` 可关闭自然生成。

概率判定通过后，仍需满足最小间距与地形条件，因此 `5%` 表示尝试概率，并不保证每 20 个区块生成一个锚点。锚点只在地表有完整的 `2×2×4` 空间、且下方有 `2×2` 坚实支撑时生成，初始为未激活状态。自然生成只发生在新生成的区块，不会补生成旧区块。

```toml
["Anchor generation"]
minimumDistance = 1000
generationChance = 0.05
```
