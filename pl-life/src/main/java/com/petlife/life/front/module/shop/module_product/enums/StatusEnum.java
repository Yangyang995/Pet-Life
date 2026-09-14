package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum StatusEnum {

    DISABLE(0, "禁用"),
    ENABLE(1, "启用")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    StatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
