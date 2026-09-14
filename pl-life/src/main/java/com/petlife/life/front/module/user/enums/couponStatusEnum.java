package com.petlife.life.front.module.user.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum couponStatusEnum {
    /**
     * 未使用
     */
    UNUSED(0, "未使用"),
    /**
     * 已使用
     */
    USED(1, "已使用"),
    /**
     * 已过期
     */
    EXPIRED(2, "已过期");
    @EnumValue
    private final Integer code;
    @JsonValue
    private final String info;

    couponStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }
}
