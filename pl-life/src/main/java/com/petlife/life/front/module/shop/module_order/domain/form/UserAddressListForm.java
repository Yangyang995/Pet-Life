package com.petlife.life.front.module.shop.module_order.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * UserAddressListForm
 * </p>
 * 用户查询地址列表表单
 * @author han
 * @Date 2026/3/29 11:11
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserAddressListForm extends PageParam {

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "街道/镇/乡")
    private String street;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

}
