package com.petlife.life.front.module.pet.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
@Data
public class Deworming {
    @Schema(description = "疫苗ID")
    private Long id;
    @Schema(description = "疫苗名称")
    private String medicine;
    @Schema(description = "接种日期")
    private LocalDate date;
    @Schema(description = "下一次提醒日期")
    private LocalDate nextReminderDate;
}
