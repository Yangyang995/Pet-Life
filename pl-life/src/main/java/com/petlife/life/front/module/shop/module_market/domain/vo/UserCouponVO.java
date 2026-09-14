package com.petlife.life.front.module.shop.module_market.domain.vo;

import com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * UserCouponVO
 * </p>
 *
 * @author han
 * @Date 2026/4/14 12:31
 */
@Data
public class UserCouponVO {

    @Schema(description = "优惠券id")
    private String id;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠券类型(1-平台优惠券/2-店铺优惠券)")
    private CouponTypeEnum couponType;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "满减金额/折扣比列")
    private Double discount;

    @Schema(description = "优惠券最低使用金额")
    private Double minAmount;

    @Schema(description = "适用商铺id")
    private Long usedToShop;

    @Schema(description = "适用店铺名称")
    private String usedToShopName;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "适用商品类型")
    private Long usedToProductType;

    @Schema(description = "适用商品类型名称")
    private String usedToProductTypeName;

    @Schema(description = "优惠券领取时间")
    private LocalDateTime receiveTime;

    @Schema(description = "优惠券过期时间")
    private LocalDateTime expireTime;


}
