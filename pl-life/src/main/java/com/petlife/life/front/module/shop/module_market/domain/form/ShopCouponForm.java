package com.petlife.life.front.module.shop.module_market.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ShopCouponForm
 * </p>
 * 优惠券查询表单
 * @author han
 * @Date 2026/4/13 15:17
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopCouponForm extends PageParam {


    @Schema(description = "优惠券编号(一般用于兑换)")
    private String couponSn;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "状态(0-禁用/1-启用)")
    private StatusEnum status;


}
