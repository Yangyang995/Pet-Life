package com.petlife.life.front.module.foster.domain.query;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 寄养方地图查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "寄养方地图查询参数")
public class ProviderMapQuery extends PageParam {

    @Schema(description = "地图边界-最小经度")
    private Double minLng;

    @Schema(description = "地图边界-最大经度")
    private Double maxLng;

    @Schema(description = "地图边界-最小纬度")
    private Double minLat;

    @Schema(description = "地图边界-最大纬度")
    private Double maxLat;

    @Schema(description = "用户经度")
    private Double userLng;

    @Schema(description = "用户纬度")
    private Double userLat;

    @Schema(description = "搜索半径（公里）")
    private Double radius;

    @Schema(description = "类型 1:个人 2:机构")
    private Integer providerType;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "可接待宠物类型")
    private List<PetTypeEnum> petTypes;

    @Schema(description = "最小价格")
    private BigDecimal minPrice;

    @Schema(description = "最大价格")
    private BigDecimal maxPrice;

    @Schema(description = "最小评分")
    private Double minScore;

    @Schema(description = "关键词搜索（名称、描述）")
    private String keyword;
}