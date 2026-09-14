package com.petlife.life.front.module.shop.module_comment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ProductScoreEnums {

    GOOD(1, "好评"),
    MEDIUM(2, "中评"),
    BAD(3, "差评"),
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    ProductScoreEnums(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }


}
