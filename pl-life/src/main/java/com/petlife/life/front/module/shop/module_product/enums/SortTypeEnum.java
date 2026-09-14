package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum SortTypeEnum {

    PRICE_ASCENDING(1, "价格升序"),
    PRICE_DESCENDING(2, "价格降序"),
    SALES_ASCENDED(3, "销量升序"),
    SALES_DESCENDED(4, "销量降序")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    SortTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
