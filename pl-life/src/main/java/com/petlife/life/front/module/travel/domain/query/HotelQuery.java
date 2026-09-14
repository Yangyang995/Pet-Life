package com.petlife.life.front.module.travel.domain.query;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 酒店查询条件
 */
@Data
@Schema(description = "酒店查询条件")
public class HotelQuery extends PageParam {
    
    @Schema(description = "酒店名称（模糊查询）")
    private String name;
    
    @Schema(description = "是否允许带宠物")
    private Integer isPetFriendly;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "区县")
    private String district;
    
    @Schema(description = "最小星级")
    private Integer minStarLevel;
    
    @Schema(description = "最大星级")
    private Integer maxStarLevel;
    
    @Schema(description = "最小评分")
    private BigDecimal minRating;
    
    @Schema(description = "最大评分")
    private BigDecimal maxRating;

    
    @Schema(description = "当前经度（用于距离排序）")
    private BigDecimal currentLongitude;
    
    @Schema(description = "当前纬度（用于距离排序）")
    private BigDecimal currentLatitude;
    
    @Schema(description = "最大距离（米，用于距离筛选）")
    private Double maxDistance;


}