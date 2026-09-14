package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum LevelEnum {

    LEVEL_1(1, "一级"),
    LEVEL_2(2, "二级"),
    LEVEL_3(3, "三级")
    ;
    @EnumValue
    private final int level;
    @JsonValue
    private final String desc;

    LevelEnum(int level, String desc) {
        this.level = level;
        this.desc = desc;
    }


}
