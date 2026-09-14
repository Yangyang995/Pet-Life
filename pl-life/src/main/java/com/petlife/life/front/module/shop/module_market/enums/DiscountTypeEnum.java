package com.petlife.life.front.module.shop.module_market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum DiscountTypeEnum {

    FULL_MINUS(1, "满减"),
    DISCOUNT(2, "折扣")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    DiscountTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
