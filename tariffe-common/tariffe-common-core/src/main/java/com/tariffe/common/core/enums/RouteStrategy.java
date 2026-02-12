package com.tariffe.common.core.enums;

/**
 * Route strategy enum for channel selection.
 */
public enum RouteStrategy {
    COST_PRIORITY("成本优先", "选择成本最低的渠道"),
    SUCCESS_RATE_PRIORITY("成功率优先", "选择历史成功率最高的渠道"),
    SPEED_PRIORITY("速度优先", "选择响应最快的渠道"),
    BALANCED("均衡模式", "综合评分选择最优渠道");

    private final String name;
    private final String description;

    RouteStrategy(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
