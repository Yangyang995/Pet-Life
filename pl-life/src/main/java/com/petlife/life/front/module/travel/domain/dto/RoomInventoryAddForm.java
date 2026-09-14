package com.petlife.life.front.module.travel.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "房间库存DTO")
@Data
public class RoomInventoryAddForm {
    @NotNull(message = "酒店ID不能为空")
    @Schema(description = "酒店ID")
    private Long hotelId;
    @NotNull(message = "房型ID不能为空")
    @Schema(description = "房型ID")
    private Long roomTypeId;
    @NotNull(message = "价格库存日历不能为空")
    @Schema(description = "价格库存日历")
    private List<priceDate> priceDates;
    @Data
   public static class priceDate{
        @Schema(description = "销售日期")
        @NotNull(message = "销售日期不能为空")
        private LocalDate saleDate;
        @Schema(description = "价格")
        @NotNull(message = "价格不能为空")
        private BigDecimal price;
        @Schema(description = "总库存")
        @NotNull(message = "总库存不能为空")
        private Integer totalCount;
        @Schema(description = "状态 1-正常 0-停用")
        @NotNull(message = "状态不能为空")
        private Integer status;
    }
}
