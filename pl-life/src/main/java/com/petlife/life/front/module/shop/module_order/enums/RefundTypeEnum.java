package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum RefundTypeEnum {

    ONLY_REFUND(1, "仅退款"),
    REFUND_RETURN(2, "退款退货")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    RefundTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
