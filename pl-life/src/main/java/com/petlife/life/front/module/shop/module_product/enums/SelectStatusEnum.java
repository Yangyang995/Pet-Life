package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum SelectStatusEnum {

    NOT_SELECT(0, "未选中"),
    SELECT(1, "选中")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    SelectStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }


    public static SelectStatusEnum getByValue(Integer selectStatus) {
        for (SelectStatusEnum value : SelectStatusEnum.values()) {
            if (value.value == selectStatus) {
                return value;
            }
        }
        return null;
    }
}
