package com.petlife.life.front.module.foster.domain.query;


import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
/**
 * 查询寄养方地图列表（支持地图边界、距离排序、智能筛选） 利用redis查询参数
 */
public class ProviderQueryByRedis extends PageParam {
    /**
     * 用户经度
     */
    @Schema(description = "用户经度")
    @NotNull(message = "用户经度不能为空")
    private Double userLng;
    /**
     * 用户纬度
     */
    @Schema(description = "用户纬度")
    @NotNull(message = "用户纬度不能为空")
    private Double userLat;
    /**
     * 半径（公里）
     */
    @Schema(description = "半径（公里） 默认值为5.0")
    private Double radius = 5.0;
    /**
     * 搜索关键词
     */
    @Schema(description = "搜索关键词")
    private String keyword;
    /**
     * 寄养方类型 1:个人 2:机构
     */
    @Schema(description = "寄养方类型 1:个人 2:机构")
    @JsonSetter(nulls = Nulls.SKIP)
    private ProviderTypeEnum providerType;
    /**
     * 寄养方名称
     */
    @Schema(description = "寄养方名称")
    private String name;

    /**
     *  评分
     */
     @Schema(description = "最低评分")
     private BigDecimal ratingMin;

}
