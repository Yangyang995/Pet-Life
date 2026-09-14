package com.petlife.base.common.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 基础枚举接口
 * 所有需要支持数据库存储的枚举都应该实现此接口
 */
public interface BaseEnum {

    /**
     * 获取枚举值（用于数据库存储）
     */
    Integer getValue();

    /**
     * 获取枚举描述（用于显示）
     */
    String getDescription();

    /**
     * 根据值获取枚举实例（通用方法）
     * @param value 枚举值
     * @param enumClass 枚举类
     * @param <E> 枚举类型
     * @return 枚举实例
     */
    static <E extends Enum<E> & BaseEnum> E getEnumByValue(Integer value, Class<E> enumClass) {
        for (E enumConstant : enumClass.getEnumConstants()) {
            if (enumConstant.getValue().equals(value)) {
                return enumConstant;
            }
        }
        return null;
    }

    /**
     * 将数据库存储的字符串转换为枚举列表（通用方法）
     * @param dbValue 数据库存储的字符串
     * @param enumClass 枚举类
     * @param <E> 枚举类型
     * @return 枚举列表
     */
    static <E extends Enum<E> & BaseEnum> List<E> parseListFromString(String dbValue, Class<E> enumClass) {
        if (dbValue == null || dbValue.isEmpty()) {
            return new ArrayList<>();
        }

        return Arrays.stream(dbValue.split(","))
                .map(String::trim)
                .map(Integer::valueOf)
                .map(value -> getEnumByValue(value, enumClass))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 将枚举列表转换为数据库存储的字符串（通用方法）
     * @param enums 枚举列表
     * @param <E> 枚举类型
     * @return 数据库存储的字符串
     */
    static <E extends BaseEnum> String formatListToString(List<E> enums) {
        if (enums == null || enums.isEmpty()) {
            return "";
        }

        return enums.stream()
                .map(BaseEnum::getValue)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}