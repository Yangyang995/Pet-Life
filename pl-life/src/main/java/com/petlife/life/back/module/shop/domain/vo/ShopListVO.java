package com.petlife.life.back.module.shop.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopListVO
 * </p>
 * 后台店铺列表VO
 * @author han
 * @Date 2026/3/21 09:21
 */
@Data
public class ShopListVO {
    @Schema(description = "商铺id")
    private String id;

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

    @Schema(description = "商铺拥有者所在区县")
    private String district;

    @Schema(description = "商铺详细地址")
    private String address;

    @Schema(description = "商铺简介")
    private String description;

    @Schema(description = "店铺状态（0-未开业，1-正常营业，2-暂停营业，3-违规冻结，4-已注销）")
    private ShopStatusEnum status;

    @Schema(description = "开业时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime openTime;

    @Schema(description = "最近关门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTime;

    @Schema(description = "商铺信誉分(1-5分)")
    private Integer creditScore;

    @Schema(description = "累计销售订单数")
    private Long salesCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
