package com.petlife.life.front.module.pet.domain.form;

import com.petlife.life.front.module.pet.enums.GenderEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import com.petlife.life.front.module.pet.enums.SterilizationEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PetAddForm {

    /**
     * 主人ID
     */
    @NotNull(message = "主人ID不能为空")
    @Schema(description = "主人ID")
    private Long userId;

    /**
     * 宠物名称
     */
    @NotBlank(message = "宠物名称不能为空")
    @Schema(description = "宠物名称")
    private String name;


    @NotNull(message = "宠物类型不能为空")
    @Schema(description = "宠物类型")
    private PetTypeEnum type;

    /**
     * 品种
     */
    @NotBlank(message = "品种不能为空")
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
    @NotNull(message = "性别不能为空")
    @Schema(description = "性别:1-公,2-母")
    private GenderEnum gender;

    /**
     * 生日
     */
    @NotNull(message = "生日不能为空")
    @Schema(description = "生日")
    private LocalDate birthday;

    /**
     * 体重(kg)
     */
    @NotNull(message = "体重不能为空")
    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    /**
     * 绝育情况:0-未绝育,1-已绝育
     */
    @NotNull(message = "绝育情况不能为空")
    @Schema(description = "绝育情况:0-未绝育,1-已绝育")
    private SterilizationEnum sterilization;

    /**
     * 健康状态
     */
    @NotBlank(message = "健康状态不能为空")
    @Schema(description = "健康状态")
    private String healthStatus;


    /**
     * 性格标签 : 逗号分隔
     */
    @NotBlank(message = "性格标签不能为空")
    @Schema(description = "性格标签 : 逗号分隔")
    private List<String> characterTags;
}