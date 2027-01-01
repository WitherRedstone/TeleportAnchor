package com.chinaex123.teleport_anchor.api;

/** 服务器对一次传送尝试的判定结果。 */
public enum TeleportResult {
    /** 玩家已被传送，并已扣除所配置的代价（如有）。 */
    SUCCESS,
    /** 目的地不存在、未启用，或位于世界边界之外。 */
    UNAVAILABLE,
    /** 在目的地附近未找到安全的落点。 */
    UNSAFE,
    /** 玩家当前状态不允许传送，或移动被 Minecraft 取消。 */
    CANCELLED,
    /** 服务器已禁用跨维度传送。 */
    CROSS_DIMENSION,
    /** 玩家无法支付所配置的经验等级代价。 */
    NOT_ENOUGH_LEVELS,
    /** 在扣除经验等级代价后，玩家无法支付所需的积分代价。 */
    NOT_ENOUGH_POINTS
}
