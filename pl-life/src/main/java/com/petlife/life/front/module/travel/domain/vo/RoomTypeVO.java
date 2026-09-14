package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 房间类型视图对象
 */
@Data
@Schema(description = "房间类型视图对象")
public class RoomTypeVO {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "酒店ID")
    private Long hotelId;
    
    @Schema(description = "房型名称")
    private String roomName;
    
    @Schema(description = "床型")
    private String bedType;
    
    @Schema(description = "基础价格")
    private BigDecimal basePrice;
    
    @Schema(description = "描述")
    private String description;
    
    @Schema(description = "宠物政策ID")
    private Long petPolicyId;
    
    @Schema(description = "最大入住人数")
    private Integer maxPeople;
    
    @Schema(description = "图片")
    private List<String> picture;
    
    @Schema(description = "房间总数量")
    private Integer totalCount;
    
    @Schema(description = "剩余数量")
    private Integer remainingCount;
    
    @Schema(description = "状态")
    private Integer status;
    
    @Schema(description = "宠物政策信息")
    private PetPolicyVO petPolicy;
}