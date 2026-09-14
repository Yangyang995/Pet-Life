package com.petlife.life.front.module.foster.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 寄养方类型枚举
 */
@Getter
public enum ProviderTypeEnum {
    PERSONAL(1, "个人"),
    ORGANIZATION(2, "机构");

    @EnumValue
    private final Integer value;
    @JsonValue
    private final String desc;

    ProviderTypeEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ProviderTypeEnum getByValue(Integer value) {
        for (ProviderTypeEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }
}