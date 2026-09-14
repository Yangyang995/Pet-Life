package com.petlife.life.front.module.shop.module_market.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * <p>
 * CouponsVO   商品优惠券实体类
 * </p>
 *
 * @author han
 * @since 2025/11/14
 */
@Data
public class ShopCouponVO {

    @Schema(description = "优惠券id")
    private String id;

    @Schema(description = "优惠券编号(一般用于兑换)")
    private String couponSn;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "满减金额/折扣比列")
    private Double discount;

    @Schema(description = "优惠券最低使用金额")
    private Double minAmount;

    @Schema(description = "适用商铺id")
    private String usedToShop;

    @Schema(description = "适用店铺名称")
    private String usedToShopName;

    @Schema(description = "用户限领数量")
    private Integer perLimit;

    @Schema(description = "优惠券发行总数量")
    private Long totalCount;

    @Schema(description = "优惠券已使用数量")
    private Long usedCount;

    @Schema(description = "优惠券已领取数量")
    private Long receiveCount;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "优惠券生效时间")
    private LocalDateTime startTime;

    @Schema(description = "优惠券失效时间")
    private LocalDateTime endTime;

    @Schema(description = "生效天数")
    private int validDays;

    @Schema(description = "适用商品类型")
    private Long usedToProductType;

    @Schema(description = "适用商品类型名称")
    private String usedToProductTypeName;

    @Schema(description = "状态(0-禁用/1-启用)")
    private StatusEnum status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}
