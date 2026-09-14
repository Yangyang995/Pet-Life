package com.petlife.life.front.module.shop.module_comment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CommentReplyTypeEnums {

        PLATFORM_REPLY(0,"平台回复"),
        MERCHANT_REPLY(1, "商家回复"),
        USER_REPLY(2, "用户回复")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    CommentReplyTypeEnums(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
