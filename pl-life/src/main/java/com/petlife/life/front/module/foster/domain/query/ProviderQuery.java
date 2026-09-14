package com.petlife.life.front.module.foster.domain.query;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.foster.enums.ProviderStatusEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 寄养方查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "寄养方查询参数")
public class ProviderQuery extends PageParam {

    @Schema(description = "类型 1:个人 2:机构")
    private Integer providerType;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "状态 0:待审核 1:已审核 2:已拒绝 3:已禁用")
    @JsonSetter(nulls = Nulls.SKIP)
    private ProviderStatusEnum status;

    @Schema(description = "最小评分")
    private Double minScore;

    @Schema(description = "最大评分")
    private Double maxScore;

    @Schema(description = "可接待宠物类型")
    private List<PetTypeEnum> petTypes;

    @Schema(description = "关键词搜索（名称、描述）")
    private String keyword;
}