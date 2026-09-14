package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * <p>
 * ShopAddForm
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Data
public class ShopAddForm {
    @Schema(description = "商铺名称")
    @NotBlank(message = "商铺名称不能为空")
    private String shopName;

    @Schema(description = "商铺头像")
    @NotBlank(message = "商铺头像不能为空")
    private String shopAvatar;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    @NotNull(message = "店铺类型不能为空")
    private ShopTypeEnum shopType;

    @Schema(description = "营业执照图片URL(企业店必填，其他的可以不用)")
    private String businessLicense;

    @Schema(description = "经营者身份证正面URL")
    @NotBlank(message = "经营者身份证正面照不能为空")
    private String idCardFront;

    @Schema(description = "经营者身份证反面URL")
    @NotBlank(message = "经营者身份证反面照不能为空")
    private String idCardBack;

    @Schema(description = "商铺拥有者真实姓名")
    @NotBlank(message = "商铺拥有者真实姓名不能为空")
    private String contactName;

    @Schema(description = "商铺拥有者电话")
    @NotBlank(message = "商铺拥有者电话不能为空")
    private String contactPhone;

    @Schema(description = "商铺拥有者邮箱")
    private String contactEmail;

    @Schema(description = "商铺所在省份")
    @NotBlank(message = "商铺所在省份不能为空")
    private String province;

    @Schema(description = "商铺所在城市")
    @NotBlank(message = "商铺所在城市不能为空")
    private String city;

    @Schema(description = "商铺所在区/县")
    @NotBlank(message = "商铺所在区/县不能为空")
    private String district;

    @Schema(description = "商铺详细地址")
    @NotBlank(message = "商铺详细地址不能为空")
    private String address;

    @Schema(description = "商铺简介")
    private String description;

}
