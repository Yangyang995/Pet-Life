package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 宠物政策视图对象
 */
@Data
@Schema(description = "宠物政策视图对象")
public class PetPolicyVO {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "产品ID")
    private Long productId;
    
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