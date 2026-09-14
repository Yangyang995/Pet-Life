package com.petlife.life.back.module.shop.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductAuditEntity
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Data
@TableName("t_shop_product_audit")
@Accessors(chain = true)
public class ProductAuditEntity {

    @Schema(description = "商品审核记录id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "商品id")
    private Long productId;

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
    private Long shopId;

    @Schema(description = "商品编号")
    private String productSn;

    @Schema(description = "商品主标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "所属品牌")
    private Long brandId;

    @Schema(description = "商品父级类型")
    private Long typeParent;

    @Schema(description = "商品子级类型")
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

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除,1-已删除)")
    private Integer isDeleted;

    @Schema(description = "审核类型(1-商品添加/2-商品修改)")
    private AuditTypeEnum auditType;

}
