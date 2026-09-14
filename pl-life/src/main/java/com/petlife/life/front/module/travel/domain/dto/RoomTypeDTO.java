package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 房间类型数据传输对象
 */
@Data
@Schema(description = "房间类型数据传输对象")
public class RoomTypeDTO {
    
    @NotNull(message = "酒店ID不能为空")
    @Schema(description = "酒店ID")
    private Long hotelId;
    
    @NotBlank(message = "房型名称不能为空")
    @Schema(description = "房型名称")
    private String roomName;
    
    @Schema(description = "床型")
    private String bedType;

    @NotNull(message = "基础价格不能为空")
    @Schema(description = "基础价格")
    private BigDecimal basePrice;
    
    @Schema(description = "描述")
    private String description;

    
    @NotNull(message = "最大入住人数不能为空")
    @Schema(description = "最大入住人数")
    private Integer maxPeople;
    
    @Schema(description = "图片")
    private List<String> picture;

    @Schema(description = "房间类型状态 1 正常 2 停用")
    private Integer status;
}