package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum RefundStatusEnum {

    PENDING(0, "待商家审核"),
    APPROVED(1, "审核 通过"),
    REJECTED(2, "审核拒绝"),
    USER_SHIPPED(3, "用户已发货"),
    MERCHANT_SHIPPED(4, "商家已收货（待退款）"),
    REFUND_SUCCESS(5, "退款成功（完成）");
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    RefundStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
