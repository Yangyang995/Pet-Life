package com.petlife.life.front.module.shop.module_market.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * UserCouponForm
 * </p>
 *
 * @author han
 * @Date 2026/4/14 12:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserCouponForm extends PageParam {

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠券类型(1-平台优惠券/2-店铺优惠券)")
    private CouponTypeEnum couponType;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "排序字段(1-最先领取优先排序(默认)/2-快失效排序)")
    private Integer sortOrder;

    @Schema(description = "可选功能：优惠券历史状态(1:已使用,2:已过期)")
    private couponStatusEnum couponStatus;


}
