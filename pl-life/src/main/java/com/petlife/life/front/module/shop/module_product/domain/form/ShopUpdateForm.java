package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ShopUpdateForm
 * </p>
 *
 * @author han
 * @since 2025/11/26
 */
@Data
public class ShopUpdateForm {

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商铺头像")
    private String shopAvatar;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    private ShopTypeEnum shopType;

    @Schema(description = "营业执照图片URL(企业店必填，其他的可以不用)")
    private String businessLicense;

    @Schema(description = "经营者身份证正面URL")
    private String idCardFront;

    @Schema(description = "经营者身份证反面URL")
    private String idCardBack;

    @Schema(description = "商铺拥有者真实姓名")
    private String contactName;

    @Schema(description = "商铺拥有者电话")
    private String contactPhone;

    @Schema(description = "商铺拥有者邮箱")
    private String contactEmail;

    @Schema(description = "商铺所在省份")
    private String province;

    @Schema(description = "商铺所在城市")
    private String city;

    @Schema(description = "商铺所在区/县")
    private String district;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "商铺简介")
    private String description;

}
