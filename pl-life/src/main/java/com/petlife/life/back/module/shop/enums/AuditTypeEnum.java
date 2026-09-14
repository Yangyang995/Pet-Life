package com.petlife.life.back.module.shop.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum AuditTypeEnum {

    ADD_AUDIT(1, "添加审核"),
    UPDATE_AUDIT(2, "更新审核")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    AuditTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
