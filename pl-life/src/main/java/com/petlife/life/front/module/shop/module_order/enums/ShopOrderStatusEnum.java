package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ShopOrderStatusEnum {


    WAIT_PAY(0, "待付款"),
    WAIT_DELIVER(1, "待发货"),
    WAIT_RECEIVE(2, "待收货"),
    WAIT_COMMENT(3, "待评价"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消"),
    REFUNDING(6, "退款中"),
    REFUNDED(7, "退款完成")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    ShopOrderStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
