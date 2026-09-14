package com.petlife.life.front.module.user.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum UserRoleEnum {
    REGULAR_USER(1L, "普通用户"),
    VERIFIED_USER(2L, "认证用户"),
    ADMIN(3L, "管理员")
    ;

    @EnumValue
    private final Long value;
    @JsonValue
    private final String desc;

    UserRoleEnum(Long value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
