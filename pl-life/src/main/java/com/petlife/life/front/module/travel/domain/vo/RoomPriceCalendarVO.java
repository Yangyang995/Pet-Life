package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 房间价格日历视图对象
 */
@Data
@Schema(description = "房间价格日历视图对象")
public class RoomPriceCalendarVO {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "房型ID")
    private Long roomId;
    
    @Schema(description = "日期")
    private LocalDate priceDate;
    
    @Schema(description = "当天价格")
    private BigDecimal price;
    
    @Schema(description = "当天总库存")
    private Integer totalCount;
    
    @Schema(description = "剩余库存")
    private Integer remainingCount;
    
    @Schema(description = "1可预订 0不可预订")
    private Integer status;
}