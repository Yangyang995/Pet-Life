package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ShopTypeEnum {

    INDIVIDUAL_STORE(1, "个人店"),
    CORPORATE_STORES(2, "企业店"),
    FLAGSHIP_STORE(3, "旗舰店"),
    EXCLUSIVE_AGENCY(4, "专卖店"),
    TYPE_EMPTY(5, " ")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    ShopTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
