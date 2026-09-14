package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 宠物政策实体类
 * 
 * @author PetLife
 * @TableName t_pet_policy
 */
@Data
@TableName("t_pet_policy")
@Schema(description = "宠物政策实体类")
public class PetPolicyEntity {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "产品类别id 1:酒店 2 ： 景区" )
    private Integer typeId;
    
    @TableField("provider_id")
    @Schema(description = "景区ID、酒店ID")
    private Long providerId;
    
    @TableField("pet_size")
    @Schema(description = "允许体型 小型/中型/大型")
    private String petSize;
    
    @TableField("max_pet_count")
    @Schema(description = "最多宠物数量")
    private Integer maxPetCount;
    
    @TableField("weight_limit")
    @Schema(description = "重量限制(kg)")
    private Integer weightLimit;
    
    @TableField("extra_fee")
    @Schema(description = "宠物附加费用")
    private BigDecimal extraFee;
    
    @Schema(description = "描述")
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}