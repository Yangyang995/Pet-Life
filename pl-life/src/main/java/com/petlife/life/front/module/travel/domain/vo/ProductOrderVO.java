package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 产品订单视图对象
 */
@Data
@Schema(description = "产品订单视图对象")
public class ProductOrderVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "解析得到的酒店ID（详情接口填充，用于展示）")
    private Long hotelId;

    @Schema(description = "产品/房型ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "间数/数量")
    private Integer productCount;

    @Schema(description = "人数")
    private Integer personNum;

    @Schema(description = "入住日")
    private LocalDate checkInDate;

    @Schema(description = "离店日（不含）")
    private LocalDate checkOutDate;

    @Schema(description = "入住时间")
    private LocalDateTime checkInTime;

    @Schema(description = "离店时间")
    private LocalDateTime checkOutTime;

    @Schema(description = "是否携带宠物")
    private Boolean hasPet;

    @Schema(description = "用户备注")
    private String userNote;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "实付金额")
    private BigDecimal actualAmount;

    @Schema(description = "0待支付 1已支付 2已取消 3已完成")
    private Integer status;

    @Schema(description = "待支付过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    @Schema(description = "房型信息")
    private RoomTypeVO productInfo;

    @Schema(description = "酒店信息")
    private HotelVO hotelInfo;
}
