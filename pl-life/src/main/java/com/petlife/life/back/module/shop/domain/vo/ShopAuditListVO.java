package com.petlife.life.back.module.shop.domain.vo;

import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopAuditListVO
 * </p>
 * 店铺审批列表查询结果
 * @author han
 * @Date 2026/3/21 10:24
 */
@Data
public class ShopAuditListVO {
    @Schema(description = "审批id")
    private String id;

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "用户id(一个用户只能拥有一个商铺)")
    private Long userId;

    @Schema(description = "审批状态")
    private AuditResultEnum auditResult;

    @Schema(description = "审核类型(1-添加审核/2-修改审核)")
    private AuditTypeEnum auditType;

    @Schema(description = "审核人id")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核意见/原因")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商铺头像")
    private String shopAvatar;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    private ShopTypeEnum shopType;

    @Schema(description = "营业执照图片URL(企业店必填，其他可以不用)")
    private String businessLicense;

    @Schema(description = "法人身份证正面URL")
    private String idCardFront;

    @Schema(description = "法人身份证反面URL")
    private String idCardBack;

    @Schema(description = "商铺拥有者真实姓名")
    private String contactName;

    @Schema(description = "商铺拥有者电话")
    private String contactPhone;

    @Schema(description = "商铺拥有者邮箱")
    private String contactEmail;

    @Schema(description = "商铺拥有者所在省份")
    private String province;

    @Schema(description = "商铺拥有者所在城市")
    private String city;

    @Schema(description = "商铺拥有者所在区县")
    private String district;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "商铺简介")
    private String description;

}
