package com.petlife.life.front.module.travel.domain.enums;


import lombok.Getter;

@Getter
public enum ProductCategoryEnum {
    HOTEL(1L, "酒店"),
    SCENE(2L, "景点");

    private final Long categoryId;
    private final String categoryName;

    ProductCategoryEnum(Long categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }
}
