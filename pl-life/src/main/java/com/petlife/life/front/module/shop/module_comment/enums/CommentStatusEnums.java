package com.petlife.life.front.module.shop.module_comment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CommentStatusEnums {

    NORMAL(1, "正常"),
    HIDE(2, "隐藏"),
    VIOLATION(3, "违规"),
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    CommentStatusEnums(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
