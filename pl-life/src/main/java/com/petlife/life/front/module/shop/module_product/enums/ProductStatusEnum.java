package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ProductStatusEnum {

    REMOVED_FROM_THE_SHELVES(0, "下架(审核不通过或主动下架)"),
    SHELVES(1, "上架"),
    UNDER_REVIEW(2, "审核中"),
    BANNED(3, "封禁"),
    PRODUCT_AUDIT_PASS(4,"审核通过"),
    PRODUCT_AUDIT_FAIL(5,"审核失败")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    ProductStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }



}
