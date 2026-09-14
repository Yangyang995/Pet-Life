package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 宠物政策数据传输对象
 */
@Data
@Schema(description = "宠物政策数据传输对象")
public class PetPolicyDTO {

    @Schema(description = "景区ID、酒店ID")
    private Long providerId;

    @Schema(description = "类别ID 1:酒店 2 ： 景区")
    private Integer typeId;

    @Schema(description = "允许体型 小型/中型/大型")
    private String petSize;
    
    @Schema(description = "最多宠物数量")
    private Integer maxPetCount;
    
    @Schema(description = "重量限制(kg)")
    private Integer weightLimit;
    
    @Schema(description = "宠物附加费用")
    private BigDecimal extraFee;
    
    @Schema(description = "描述")
    private String description;
}