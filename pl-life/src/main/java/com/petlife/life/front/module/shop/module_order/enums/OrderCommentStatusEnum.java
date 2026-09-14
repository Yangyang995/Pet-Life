package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum OrderCommentStatusEnum {

    WAIT_COMMENT(0, "待评价"),
    COMMENTED(1, "已评价"),
    COMMENTED_AGAIN(2, "已追评"),
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    OrderCommentStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
