package com.petlife.life.front.module.pet.domain.form;

import com.petlife.life.front.module.pet.enums.GenderEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import com.petlife.life.front.module.pet.enums.SterilizationEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PetUpdateForm {

    /**
     * 宠物ID
     */
    @NotNull(message = "宠物ID不能为空")
    @Schema(description = "宠物ID")
    private Long id;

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
}