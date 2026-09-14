package com.petlife.life.front.module.pet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum GenderEnum {
    MALE("公", 1),
    FEMALE("母", 2);
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String desc;

    GenderEnum(String desc, Integer value) {
        this.desc = desc;
        this.value = value;
    }
    public static GenderEnum getByValue(String value) {
        for (GenderEnum item : values()) {
            if (item.getValue().equals(value)) {
                return item;
            }
        }
        return null;
    }
}
