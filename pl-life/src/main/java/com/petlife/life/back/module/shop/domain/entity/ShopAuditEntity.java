package com.petlife.life.back.module.shop.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopAuditEntity
 * </p>
 *
 * @author han
 * @since 2025/11/26
 */
@Data
@TableName("t_shop_audit")
@Accessors(chain = true)
public class ShopAuditEntity {

    @Schema(description = "记录id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "商铺id")
    private Long shopId;

    @Schema(description = "1-审核通过 2-审核不通过 3-审核中")
    private AuditResultEnum auditResult;

    @Schema(description = "审核人id")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核意见")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核类型(1-商品添加/2-商品修改)")
    private AuditTypeEnum auditType;

    @Schema(description = "用户id(一个用户只能拥有一个商铺)")
    private Long userId;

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

    @Schema(description = "商铺拥有者所在区/县")
    private String district;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "店铺简介")
    private String description;

    @Schema(description = "记录创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "记录更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
