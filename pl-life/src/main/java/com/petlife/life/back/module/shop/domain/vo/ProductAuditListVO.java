package com.petlife.life.back.module.shop.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductAuditListVO
 * </p>
 * 商品审核列表查询VO
 * @author han
 * @Date 2026/3/21 11:18
 */
@Data
public class ProductAuditListVO {

    @Schema(description = "商品审核记录id")
    private String id;

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "1-审核通过 2-审核不通过 3-审核中")
    private AuditResultEnum auditResult;

    @Schema(description = "审核人id")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核意见/原因")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商品编号")
    private String productSn;

    @Schema(description = "商品主标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "所属品牌id")
    private Long brandId;

    @Schema(description = "商品父级类型id")
    private Long typeParent;

    @Schema(description = "商品子级类型id")
    private Long typeChild;

    @Schema(description = "商品销售价")
    private Double currentPrice;

    @Schema(description = "市场价")
    private Double marketPrice;

    @Schema(description = "原价")
    private Double costPrice;

    @Schema(description = "商品库存")
    private Long stock;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "轮播图(必填项,最多5张)")
    private String images;

    @Schema(description = "商品视频(仅一个,可选项)")
    private String videoUrl;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "商品重量")
    private Double productWeight;

    @Schema(description = "商品质保信息")
    private String warrantyTip;

    @Schema(description = "审核类型(1-商品添加/2-商品修改)")
    private AuditTypeEnum auditType;
}
