package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 产品订单数据传输对象
 */
@Data
@Schema(description = "产品订单数据传输对象")
public class RoomOrderDTO {
    
    @NotNull(message = "产品ID不能为空")
    @Schema(description = "产品ID/房间ID")
    private Long roomId;
    

    @Schema(description = "入住时间")
    private LocalDate checkInTime;
    

    @Schema(description = "退房时间")
    private LocalDate checkOutTime;

    @NotNull
    @Schema(description = "房间数量")
    private Integer roomCount;

    @Schema(description = "人数")
    private Integer personCount;

    @Schema(description = "用户备注")
    private String userNote;
    
    @Schema(description = "是否携带宠物")
    private Boolean hasPet;





}