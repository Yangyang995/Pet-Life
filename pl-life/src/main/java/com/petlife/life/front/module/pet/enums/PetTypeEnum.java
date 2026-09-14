package com.petlife.life.front.module.pet.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import com.petlife.base.common.domain.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

@Getter
@AllArgsConstructor
public enum PetTypeEnum implements BaseEnum, Serializable {
    CAT(1, "猫"),
    DOG(2, "狗"),
    FISH(3, "鱼"),
    BIRD(4, "鸟"),
    RABBIT(5, "兔"),
    SNAKE(6, "蛇"),
    OTHER(7, "其他")
    ;
    @EnumValue
    private final Integer value;
    @JsonValue
    private final String description;

    public static PetTypeEnum getPetTypeByValue(Integer value) {
        for (PetTypeEnum petType : PetTypeEnum.values()) {
            if (petType.value.equals(value)) {
                return petType;
            }
        }
        return null;
    }


}