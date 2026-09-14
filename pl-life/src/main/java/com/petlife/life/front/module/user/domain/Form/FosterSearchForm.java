package com.petlife.life.front.module.user.domain.Form;

import lombok.Data;

import java.util.List;

@Data
public class FosterSearchForm {
    // 搜索关键词（店家名称/宠物品种）
    private String keyword;
    // 区域
    private String province;
    // 寄养家庭类型（个人/机构，用List存选中的类型）
    private List<String> familyType;
    // 宠物类型（猫/狗/仓鼠等，用List存选中的类型）
    private List<String> petType;
    // 价格区间-最小值
    private Integer minPrice;
    // 价格区间-最大值
    private Integer maxPrice;
    // 最低评分（比如4分对应4星）
    private Integer minScore;
}