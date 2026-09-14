package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.petlife.base.common.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 房间类型实体类
 * 
 * @author PetLife
 * @TableName t_room_type
 */
@Data
@TableName("t_room_type")
@Accessors(chain = true)
@Schema(description = "房间类型实体类")
public class RoomTypeEntity {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

     @TableField("hotel_id")
    @Schema(description = "酒店ID")
    private Long hotelId;

    
    @TableField("room_name")
    @Schema(description = "房型名称")
    private String roomName;
    
    @TableField("bed_type")
    @Schema(description = "床型")
    private String bedType;
    
    @TableField("base_price")
    @Schema(description = "基础价格")
    private BigDecimal basePrice;
    
    @Schema(description = "描述")
    private String description;
    
    
    @TableField("max_people")
    @Schema(description = "最大入住人数")
    private Integer maxPeople;
    
    @Schema(description = "图片")
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> picture;

    
    
    @Schema(description = "状态")
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}