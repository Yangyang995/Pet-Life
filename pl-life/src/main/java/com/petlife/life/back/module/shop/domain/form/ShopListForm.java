package com.petlife.life.back.module.shop.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * <p>
 * ShopListForm
 * </p>
 *  分页查询商铺列表表单
 * @author han
 * @Date 2026/3/21 10:50
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopListForm extends PageParam {
    @Schema(description = "商铺id")
    private String id;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    private ShopTypeEnum shopType;

    @Schema(description = "商铺拥有者真实姓名")
    private String contactName;

    @Schema(description = "商铺拥有者电话")
    private String contactPhone;

    @Schema(description = "商铺拥有者邮箱")
    private String contactEmail;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "商铺简介")
    private String description;

    @Schema(description = "店铺状态（0-未开业，1-正常营业，2-暂停营业，3-违规冻结，4-已注销）")
    private ShopStatusEnum status;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
