package com.petlife.life.back.module.shop.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * <p>
 * AuditResultEnum  <br>
 * 审核结果枚举类
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Getter
public enum AuditResultEnum {

    AUDIT_PASS(1, "审核通过"),
    AUDIT_REFUSE(2, "审核不通过"),
    UNDER_REVIEW(3,"待审核")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    AuditResultEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
