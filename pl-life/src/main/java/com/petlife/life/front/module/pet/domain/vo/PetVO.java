package com.petlife.life.front.module.pet.domain.vo;

import com.petlife.life.front.module.pet.domain.entity.GrowthRecords;
import com.petlife.life.front.module.pet.enums.GenderEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import com.petlife.life.front.module.pet.enums.SterilizationEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PetVO  {

    /**
     * 宠物ID
     */
    @Schema(description = "宠物ID")
    private Long id;

    /**
     * 主人ID
     */
    @Schema(description = "主人ID")
    private Long userId;

    /**
     * 宠物名称
     */
    @Schema(description = "宠物名称")
    private String name;

    /**
     * 宠物类型
     */
    @Schema(description = "宠物类型")
    private PetTypeEnum type;

    /**
     * 品种
     */
    @Schema(description = "品种")
    private String breed;

    /**
     * 宠物头像
     */
    @Schema(description = "宠物头像")
    private String avatar;

    /**
     * 性别:1-公,2-母
     */
    @Schema(description = "性别:1-公,2-母")
    private GenderEnum gender;

    /**
     * 生日
     */
    @Schema(description = "生日")
    private LocalDate birthday;

    /**
     * 年龄(岁)
     */
    @Schema(description = "年龄(岁)")
    private Integer age;

    /**
     * 体重(kg)
     */
    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    /**
     * 绝育情况:0-未绝育,1-已绝育
     */
    @Schema(description = "绝育情况:0-未绝育,1-已绝育")
    private SterilizationEnum sterilization;

    /**
     * 健康状态
     */
    @Schema(description = "健康状态")
    private String healthStatus;


    /**
     * 性格标签
     */
    @Schema(description = "性格标签")
    private List<String> characterTags;


    @Schema(description = "宠物健康记录")
    private PetHealthRecordVO healthRecords;
    /**
     * 成长记录
     */
    @Schema(description = "成长记录")
    private List<GrowthRecords> growthRecords;
    
}