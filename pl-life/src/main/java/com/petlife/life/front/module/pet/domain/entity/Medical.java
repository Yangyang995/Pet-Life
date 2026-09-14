package com.petlife.life.front.module.pet.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
public class Medical {
    @Schema(description = "记录ID")
    private Long id;
    @Schema(description = "医院名称")
    private String hospital;
    @Schema(description = "药品名称")
    private String medicine;
    @Schema(description = "日期")
    private LocalDate date;
    @Schema(description = "诊断结果")
    private String diagnosis;
}
