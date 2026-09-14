package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "产品评价统计VO")
public class ProductReviewStatsVO {

    @Schema(description = "总评价数")
    private Long totalCount;

    @Schema(description = "平均评分")
    private BigDecimal averageRating;

   @Schema(description = "好评率")
   private BigDecimal positiveRate;
}