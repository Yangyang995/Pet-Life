package com.petlife.life.front.module.shop.module_order.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum PurchaseTypeEnum {


    CART_BUY(1, "购物车购买"),
    NOW_BUY(2, "立即购买")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    PurchaseTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }


}
