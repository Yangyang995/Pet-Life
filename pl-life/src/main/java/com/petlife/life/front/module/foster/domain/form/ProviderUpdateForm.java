package com.petlife.life.front.module.foster.domain.form;

import com.baomidou.mybatisplus.annotation.TableField;
import com.petlife.base.common.handler.PetTypeEnumListTypeHandler;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * 更新寄养方表单
 */
@Data
@Schema(description = "更新寄养方表单")
public class ProviderUpdateForm {

    @NotNull(message = "寄养方ID不能为空")
    @Schema(description = "寄养方ID")
    private Long id;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型 1:个人 2:机构")
    private Integer providerType;

    @NotBlank(message = "名称不能为空")
    @Length(max = 100, message = "名称长度不能超过100个字符")
    @Schema(description = "名称")
    private String name;

    @Length(max = 1000, message = "描述长度不能超过1000个字符")
    @Schema(description = "描述")
    private String description;

    @NotBlank(message = "省份不能为空")
    @Length(max = 50, message = "省份长度不能超过50个字符")
    @Schema(description = "省份")
    private String province;

    @NotBlank(message = "城市不能为空")
    @Length(max = 50, message = "城市长度不能超过50个字符")
    @Schema(description = "城市")
    private String city;

    @NotBlank(message = "区县不能为空")
    @Length(max = 50, message = "区县长度不能超过50个字符")
    @Schema(description = "区县")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Length(max = 255, message = "详细地址长度不能超过255个字符")
    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "经度")
    private Double longitude;

    @Schema(description = "纬度")
    private Double latitude;

    @Schema(description = "封面")
    private String cover;

    @Schema(description = "可接待宠物类型")
    @TableField(typeHandler = PetTypeEnumListTypeHandler.class)
    private List<PetTypeEnum> petTypes;

    @Schema(description = "环境照片JSON数组")
    private String environmentPhotos;

    @Schema(description = "资质照片JSON数组")
    private String qualificationPhotos;
}