package com.petlife.life.front.module.pet.domain.query;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
/**
 * 宠物查询参数
 */
public class PetQuery extends PageParam {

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
     * 宠物名称（模糊查询）
     */
    @Schema(description = "宠物名称（模糊查询）")
    private String name;

    /**
     * 宠物类型
     */
    @Schema(description = "宠物类型")
    private PetTypeEnum type;

    /**
     * 品种（模糊查询）
     */
    @Schema(description = "品种（模糊查询）")
    private String breed;

    /**
     * 性别:1-公,2-母
     */
    @Schema(description = "性别:1-公,2-母")
    private Integer gender;

    /**
     * 最小生日
     */
    @Schema(description = "最小生日")
    private LocalDate birthdayStart;

    /**
     * 最大生日
     */
    @Schema(description = "最大生日")
    private LocalDate birthdayEnd;

    /**
     * 最小体重
     */
    @Schema(description = "最小体重")
    private BigDecimal minWeight;

    /**
     * 最大体重
     */
    @Schema(description = "最大体重")
    private BigDecimal maxWeight;

    /**
     * 绝育情况:0-未绝育,1-已绝育
     */
    @Schema(description = "绝育情况:0-未绝育,1-已绝育")
    private Integer sterilization;

    /**
     * 健康状态（模糊查询）
     */
    @Schema(description = "健康状态（模糊查询）")
    private String healthStatus;
}