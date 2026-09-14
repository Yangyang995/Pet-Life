package com.petlife.life.front.module.travel.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
public class BookRoomDTO extends ProductOrderDTO {
    @Schema(description = "入住时间")
    private LocalDate checkInTime;

    @Schema(description = "退房时间")
    private LocalDate checkOutTime;

    @Schema(description = "人数")
    private Integer personCount;

}
