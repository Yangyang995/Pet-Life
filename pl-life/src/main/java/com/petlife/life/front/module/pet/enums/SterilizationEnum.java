package com.petlife.life.front.module.pet.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum SterilizationEnum {

    NOT_STERILIZED("未绝育",0),
    STERILIZED("已绝育",1);
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String desc;

    SterilizationEnum(String desc, Integer value) {
        this.desc = desc;
        this.value = value;
    }
    public static SterilizationEnum getByValue(String value) {
        for (SterilizationEnum item : values()) {
            if (item.getValue().equals(value)) {
                return item;
            }
        }
        return null;
    }
}
