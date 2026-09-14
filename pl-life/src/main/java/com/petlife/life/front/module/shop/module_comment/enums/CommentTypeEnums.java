package com.petlife.life.front.module.shop.module_comment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CommentTypeEnums {

    ASSESS(1, "评价"),
    COMMENT(2, "评论(评价回复)"),
    MESSAGE(3, "留言回复")
    ;

    @EnumValue
    private final int value;
    @JsonValue
    private final String desc;

    CommentTypeEnums(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static CommentTypeEnums getEnumByValue(Integer likeType) {
        for (CommentTypeEnums value : CommentTypeEnums.values()) {
            if (value.value == likeType) {
                return value;
            }
        }
        return null;
    }
}
