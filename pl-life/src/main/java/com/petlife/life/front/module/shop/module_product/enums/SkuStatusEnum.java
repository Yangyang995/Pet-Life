package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum SkuStatusEnum {

    REMOVED_FROM_THE_SHELVES(0, "下架"),
    SHELVES(1, "上架"),
    STOCK(2, "缺货"),
    AUDIT(3,"审核中"),
    SKU_AUDIT_PASS(4,"审核通过"),
    SKU_AUDIT_FAIL(5,"审核失败")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    SkuStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
