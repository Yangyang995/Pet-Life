package com.petlife.life.front.module.shop.module_order.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * <p>
 * DefaultAddressEnum
 * </p>
 *
 * @author han
 * @Date 2026/3/29 11:14
 */
@Getter
public enum DefaultAddressEnum {

    DEFAULT(1, "默认地址"),
    NOT_DEFAULT(0, "普通地址")
    ;

    @EnumValue
    private final int level;
    @JsonValue
    private final String desc;

    DefaultAddressEnum(int level, String desc) {
        this.level = level;
        this.desc = desc;
    }



}
