package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * <p>
 * CartStatusEnum
 * </p>
 *
 * @author han
 * @Date 2025/12/17 14:29
 */
@Getter
public enum CartStatusEnum {

    VALID(1, "有效"),
    INVALID(2, "失效")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    CartStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
