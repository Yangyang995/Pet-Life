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
@Schema(description = "产品订单数据基础传输对象")
public class ProductOrderDTO {

    @NotNull(message = "酒店ID不能为空")
    @Schema(description = "酒店ID（与房价日历 t_room_inventory.hotel_id 一致）")
    private Long hotelId;

    @NotNull(message = "购买物ID不能为空")
    @Schema(description = "购买物ID（房型ID room_type_id）")
    private Long productId;


    @NotNull
    @Schema(description = "房间数量/产品数量")
    private Integer productCount;

    @Schema(description = "人数")
    private Integer personNum;

    @NotNull(message = "入住日期不能为空")
    @Schema(description = "入住日（含），连住按每晚扣减日历库存")
    private LocalDate checkInDate;

    @NotNull(message = "离店日期不能为空")
    @Schema(description = "离店日（不含），即 [入住, 离店) 区间内每一日各扣 productCount")
    private LocalDate checkOutDate;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "用户备注")
    private String userNote;
    
    @Schema(description = "是否携带宠物")
    private Integer hasPet;


    @Schema(description = "优惠卷ID")
    private Long couponId;

    @Schema(description = "优惠卷数量")
    private Integer couponCount;




}