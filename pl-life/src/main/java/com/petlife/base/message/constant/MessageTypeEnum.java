package com.petlife.base.message.constant;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MessageTypeEnum {

    //站内信
    MAIL("MAIL","站内信"),

    //站内通知分类
    SYSTEM_NOTICE("SYSTEM_NOTICE", "系统通知"),
    PERSONAL_NOTICE("PERSONAL_NOTICE", "个人通知"),
    ACTIVITY_NOTICE("ACTIVITY_NOTICE", "活动通知"),
    OTHER_NOTICE("OTHER_NOTICE", "其他通知"),

    ;

    @EnumValue
    private final String value;
    @JsonValue
    private final String desc;
}
