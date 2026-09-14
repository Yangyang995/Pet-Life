package com.petlife.life.front.module.shop.module_comment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum MyCommentStatus {

    PENDING(1, "待评价"),
    COMMENTABLE(2, "可追评"),
    COMMENTED(3, "已评价")
    ;

    @EnumValue
    private final int value;

    private final String desc;

    MyCommentStatus(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * JSON 序列化时输出数字 value
     */
    @JsonValue
    public int getValue() {
        return value;
    }

    /**
     * JSON 反序列化时从数字 value 创建枚举
     * 前端传递 1 → PENDING, 2 → COMMENTABLE, 3 → COMMENTED
     */
    @JsonCreator
    public static MyCommentStatus fromValue(int value) {
        for (MyCommentStatus status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        // 未知值返回 null，不要返回 -1 或其他默认值
        return null;
    }

}
