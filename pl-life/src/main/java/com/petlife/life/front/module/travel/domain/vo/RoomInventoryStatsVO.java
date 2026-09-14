package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 房型库存统计VO
 */
@Data
@Schema(description = "房型库存统计视图对象")
public class RoomInventoryStatsVO {

    @Schema(description = "房型ID")
    private Long roomTypeId;

    @Schema(description = "库存记录数量")
    private Long totalCount;

    @Schema(description = "最早销售日期")
    private LocalDate firstDate;

    @Schema(description = "最晚销售日期")
    private LocalDate lastDate;

    @Schema(description = "库存时长（天）")
    public Long getDuration() {
        if (firstDate != null && lastDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(firstDate, lastDate) + 1;
        }
        return 0L;
    }
}

