package com.petlife.life.front.module.foster.domain.vo;

import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 寄养方地图展示VO
 */
@Data
@Schema(description = "寄养方地图展示VO")
public class ProviderMapVO {

    @Schema(description = "寄养方ID")
    private Long id;

    @Schema(description = "寄养方名称")
    private String name;

    @Schema(description = "寄养方类型 1:个人 2:机构")
    private ProviderTypeEnum providerType;

   /* @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;*/

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "综合评分")
    private BigDecimal totalScore;

    @Schema(description = "可接待宠物类型")
    private List<PetTypeEnum> petTypes;

    @Schema(description = "平均价格（元/天）")
    private BigDecimal avgPrice;

    @Schema(description = "距离（公里）")
    private Double distance;


}