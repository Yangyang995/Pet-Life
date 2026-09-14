package com.petlife.life.front.module.user.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum reviewStatusEnum {
    PENDING(0,"待审核"),
    PASS(1,"审核通过"),
    REJECT(2,"审核未通过");
    @EnumValue
    private final Integer code;
    @JsonValue
    private final String info;
    reviewStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }
}
