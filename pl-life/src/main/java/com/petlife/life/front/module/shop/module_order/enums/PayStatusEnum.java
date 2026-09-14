package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum PayStatusEnum {

    WAIT_PAY(0, "待支付"),
    PAID(1, "已支付"),
    REFUNDED(2, "已退款")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    PayStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
