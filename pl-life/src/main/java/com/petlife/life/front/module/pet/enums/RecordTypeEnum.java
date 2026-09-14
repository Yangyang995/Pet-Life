package com.petlife.life.front.module.pet.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum RecordTypeEnum {
    VACCINE(1, "疫苗"),
    DEWORMING(2, "驱虫"),
    MEDICAL(3, "病历"),
    GROWTH(4, "成长记录"),
    OTHER(5, "其他");
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String description;
    RecordTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
    public static RecordTypeEnum getRecordTypeByValue(Integer value) {
        for (RecordTypeEnum recordType : RecordTypeEnum.values()) {
            if (recordType.value.equals(value)) {
                return recordType;
            }
        }
        return null;
    }
}
