package com.petlife.life.front.module.foster.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 寄养服务类型枚举
 */
@Getter
public enum ServiceTypeEnum {
    HOME_FOSTER(1, "家庭寄养"),
    PROFESSIONAL_FOSTER(2, "专业寄养");
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String desc;

    ServiceTypeEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ServiceTypeEnum getByValue(Integer value) {
        for (ServiceTypeEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }
}