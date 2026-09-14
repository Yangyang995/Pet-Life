package com.petlife.life.front.module.shop.module_product.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum ShopStatusEnum {

    NOT_OPEN(0, "未开业(审核中)"),
    OPEN(1, "正常营业"),
    CLOSE(2, "暂停营业"),
    FROZE(3, "违规冻结"),
    CANCELLED(4, "已注销")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    ShopStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
