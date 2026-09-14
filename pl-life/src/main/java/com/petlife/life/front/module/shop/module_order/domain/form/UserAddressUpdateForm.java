package com.petlife.life.front.module.shop.module_order.domain.form;

import com.petlife.life.front.module.shop.module_order.enums.DefaultAddressEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * UserAddressUpdateForm
 * </p>
 * 用户地址更新表单
 * @author han
 * @Date 2026/3/29 11:09
 */
@Data
public class UserAddressUpdateForm {

    @Schema(description = "地址ID")
    private String addressId;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "街道/镇")
    private String street;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "是否默认地址（0-否/1-是）")
    private DefaultAddressEnum isDefault;
}
