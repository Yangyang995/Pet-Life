package com.petlife.life.front.module.travel.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "批量添加库存form表单")
public class RoomInventoryAddBatchForm {
    @NotNull
    @Schema(description = "酒店id")
    private Long hotelId;
    @NotNull
    @NotNull
    @Schema(description = "房间类型id")
    private Long roomTypeId;
    @NotNull
    @Schema(description = "起始时间")
    private LocalDate startTime;
    @NotNull
    @Schema(description = "结束时间")
    private LocalDate endTime;
    @NotNull
    @Schema(description = "价格")
    private BigDecimal price;
    @NotNull
    @Schema(description = "库存")
    private Integer totalCount;
    @NotNull
    @Schema(description = "状态")
    private Integer status;

}
