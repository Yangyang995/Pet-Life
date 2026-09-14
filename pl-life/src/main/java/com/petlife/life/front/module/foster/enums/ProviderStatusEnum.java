package com.petlife.life.front.module.foster.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 寄养方状态枚举
 */
@Getter
public enum ProviderStatusEnum {
    PENDING(0, "待审核"),
    APPROVED(1, "已审核"),
    REJECTED(2, "已拒绝"),
    DISABLED(3, "已禁用");
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String desc;

    ProviderStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ProviderStatusEnum getByValue(Integer value) {
        for (ProviderStatusEnum status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }
}