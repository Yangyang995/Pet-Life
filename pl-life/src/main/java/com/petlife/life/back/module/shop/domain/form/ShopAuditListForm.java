package com.petlife.life.back.module.shop.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ShopAuditList
 * </p>
 * 店铺审批列表查询参数
 * @author han
 * @Date 2026/3/21 10:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopAuditListForm extends PageParam {

    @Schema(description = "审批id")
    private String id;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "审核类型(1-添加审核/2-修改审核)")
    private AuditTypeEnum auditType;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    private ShopTypeEnum shopType;

    @Schema(description = "商铺拥有者真实姓名")
    private String contactName;

    @Schema(description = "商铺拥有者邮箱")
    private String contactEmail;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "商铺简介")
    private String description;


}
