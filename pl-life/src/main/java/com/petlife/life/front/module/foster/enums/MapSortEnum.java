package com.petlife.life.front.module.foster.enums;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 地图排序方式枚举
 */
@Schema(description = "地图排序方式")
public enum MapSortEnum {
    
    @Schema(description = "综合排序（距离、评分、价格权重）")
    COMPREHENSIVE("comprehensive", "综合排序"),
    
    @Schema(description = "距离最近")
    DISTANCE("distance", "距离最近"),
    
    @Schema(description = "评分最高")
    SCORE("score", "评分最高"),
    
    @Schema(description = "价格最低")
    PRICE("price", "价格最低"),
    
    @Schema(description = "接单量最多")
    ORDERS("orders", "接单量最多");
    
    private final String value;
    private final String description;
    
    MapSortEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }
    
    public String getValue() {
        return value;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据值获取枚举
     */
    public static MapSortEnum getByValue(String value) {
        for (MapSortEnum sort : MapSortEnum.values()) {
            if (sort.getValue().equals(value)) {
                return sort;
            }
        }
        return COMPREHENSIVE; // 默认返回综合排序
    }
}