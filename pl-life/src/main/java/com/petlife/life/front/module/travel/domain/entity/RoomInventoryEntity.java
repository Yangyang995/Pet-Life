package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 房间价格日历实体类
 * 
 * @author PetLife
 * @TableName t_room_price_calendar
 */
@Data
@TableName("t_room_inventory")
@Schema(description = "房间库存实体类")
public class RoomInventoryEntity {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "酒店ID")
    private Long hotelId;
    
    @TableField("room_type_id")
    @Schema(description = "房型ID")
    private Long roomTypeId;
    
    @TableField("sale_date")
    @Schema(description = "日期")
    private LocalDate saleDate;
    
    @Schema(description = "当天价格")
    private BigDecimal price;

    @Schema(description = "总库存")
    private Integer totalCount;
    

    @TableField("locked_count")
    @Schema(description = "锁定库存")
    private Integer lockedCount;

    @TableField("available_count")
    @Schema(description = "剩余库存")
    private Integer availableCount;

    @Schema(description = "状态 1-正常 0-禁用")
    private Integer status;

    @Schema(description = "版本号")
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}