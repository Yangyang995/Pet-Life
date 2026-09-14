package com.petlife.life.front.module.shop.module_market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CouponTypeEnum {

        PLATFORM_COUPONS(1, "平台优惠券"),
        SHOP_COUPONS(2, "店铺优惠券")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    CouponTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
